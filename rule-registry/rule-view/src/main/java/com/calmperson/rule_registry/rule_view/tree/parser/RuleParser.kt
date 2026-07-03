package com.calmperson.rule_registry.rule_view.tree.parser

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleNodeView
import com.calmperson.cellular_engine.rule.api.RuleNodeType.*
import com.calmperson.cellular_engine.rule.api.ValidationResult
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeEndNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.group.ActionNodeGroup
import com.calmperson.rule_registry.rule_view.tree.node.group.NodeGroup
import com.calmperson.rule_registry.rule_view.tree.node.group.ConditionNodeGroup
import com.calmperson.rule_registry.rule_view.tree.node.group.InitializationNodeGroup
import com.calmperson.rule_registry.rule_view.tree.node.group.RootNodeGroup
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import it.unimi.dsi.fastutil.objects.ObjectArrayList

internal object RuleParser {

    private const val ROOT_DOMAIN_ID = -1L
    private const val END_NODE_DOMAIN_ID = -2L

    private var level = 0

    private val buffer = ObjectArrayList<RuleTreeNode>()

    fun parse(rule: Rule?): RuleTree {
        buffer.clear()
        level = 0

        val groupsNumber = (rule?.nodeCount ?: 0) + 1
        val groups = Long2ObjectOpenHashMap<NodeGroup>(groupsNumber)

        createRoot(groups)
        rule?.view?.parse(groups)

        return RuleTree(
            nodes = ObjectArrayList(buffer),
            groups = groups
        )
    }

    private fun createRoot(groups: Long2ObjectOpenHashMap<NodeGroup>) {
        val group = RootNodeGroup.create(
            id = ROOT_DOMAIN_ID,
            textResId = R.string.begin_root
        )

        val groupSize = group.nodes.size
        val groupList = ObjectArrayList<RuleTreeNode>(groupSize)

        group.nodes.createAll(level, groupList)

        groups.put(ROOT_DOMAIN_ID, RootNodeGroup(groupList))
    }

    private fun RuleNodeView?.parse(groups: Long2ObjectOpenHashMap<NodeGroup>) {
        if (this == null) {
            buffer.add(RuleTreeEndNode(id = END_NODE_DOMAIN_ID, index = buffer.size))
            return
        }

        val nodeId = RuleTreeNode.packNodeId(id, version)
        val isValid = validation is ValidationResult.Ok

        when (val type = this.type) {

            is Initialization -> {
                val group = InitializationNodeGroup.create(
                    id = nodeId,
                    textResId = when (type) {
                        is WithSelf -> R.string.op_with_self
                        is CountNeighbors -> R.string.op_count_neighbors
                        is SumNeighbors -> R.string.op_sum_neighbors
                    },
                    textArgs = null,
                    isValid = isValid,
                    errorResId = R.string.error_expected_nodes,
                    errorArgs = (validation as? ValidationResult.Error)?.expectedTypes?.joinToString { it.simpleName!! }
                )

                val groupSize = group.nodes.size
                val groupList = ObjectArrayList<RuleTreeNode>(groupSize)

                group.nodes.createAll(level, groupList)
                left.parse(groups)

                groups.put(nodeId, InitializationNodeGroup(groupList))
            }

            is Action -> {
                val group = ActionNodeGroup.create(
                    id = nodeId,
                    textResId = when (type) {
                        is PlusSelf -> R.string.op_plus_self
                        is Returns -> R.string.op_returns
                        is And -> R.string.op_and
                        is Or -> R.string.op_or
                        is Xor -> R.string.op_xor
                        is Shr -> R.string.op_shr
                        is Shl -> R.string.op_shl
                        is Not -> R.string.op_not
                    },
                    textArgs = when (type) {
                        is Returns -> data
                        is And -> data
                        is Or -> data
                        is Xor -> data
                        is Shr -> data
                        is Shl -> data
                        else -> null
                    },
                    isValid = isValid,
                    errorResId = R.string.error_expected_nodes,
                    errorArgs = (validation as? ValidationResult.Error)?.expectedTypes?.joinToString { it.simpleName!! }
                )

                val groupSize = group.nodes.size
                val groupList = ObjectArrayList<RuleTreeNode>(groupSize)

                group.nodes.createAll(level, groupList)
                left.parse(groups)

                groups.put(nodeId, ActionNodeGroup(groupList))
            }

            is Condition -> {
                val group = ConditionNodeGroup.create(
                    id = nodeId,
                    conditionResId = when(type) {
                        is Equals -> R.string.cond_equals
                        is IsIn -> R.string.cond_is_in
                    },
                    conditionArgs = when (type) {
                        is Equals -> data
                        is IsIn -> data
                    },
                    isValid = isValid,
                    errorResId = R.string.error_expected_nodes,
                    errorArgs = (validation as? ValidationResult.Error)?.expectedTypes?.joinToString { it.simpleName!! }
                )

                val groupSize = group.then.size + group.`else`.size
                val groupList = ObjectArrayList<RuleTreeNode>(groupSize)

                group.then.createAll(level, groupList)
                left.parse(groups)

                group.`else`.createAll(++level, groupList)
                right.parse(groups)

                groups.put(nodeId, ConditionNodeGroup(groupList))
            }

        }

    }

    private fun List<RuleTreeNodeFactory>.createAll(level: Int, group: ObjectArrayList<RuleTreeNode>) {
        var i = 0
        while (i < size) {
            val node = this[i++].create(level, buffer.size)
            buffer.add(node)
            group.add(node)
        }
    }

}