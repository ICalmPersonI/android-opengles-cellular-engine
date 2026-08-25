package com.calmperson.rule_registry.rule_view.tree.parser

import com.calmperson.cellular_engine.rule.api.ArithmeticOp
import com.calmperson.cellular_engine.rule.api.BitwiseOp
import com.calmperson.cellular_engine.rule.api.ActionOp
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleNodeType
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
import com.calmperson.rule_registry.rule_view.tree.node.group.SetNodeGroup
import com.calmperson.rule_registry.rule_view.tree.node.group.RootNodeGroup
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap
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
        val groupIds = Int2LongOpenHashMap(groupsNumber)

        createRoot(groups, groupIds)
        rule?.view?.parse(groups, groupIds)

        return RuleTree(
            nodes = ObjectArrayList(buffer),
            groups = groups,
            groupIds = groupIds
        )
    }

    private fun createRoot(groups: Long2ObjectOpenHashMap<NodeGroup>, groupIds: Int2LongOpenHashMap) {
        val group = RootNodeGroup.create(
            id = ROOT_DOMAIN_ID,
            textResId = R.string.begin_root
        )

        val groupSize = group.nodes.size
        val groupList = ObjectArrayList<RuleTreeNode>(groupSize)

        group.nodes.createAll(level, groupList)

        groups.put(ROOT_DOMAIN_ID, RootNodeGroup(groupList))
        groupIds.put(ROOT_DOMAIN_ID.toInt(), ROOT_DOMAIN_ID)
    }

    private fun RuleNodeView?.parse(groups: Long2ObjectOpenHashMap<NodeGroup>, groupIds: Int2LongOpenHashMap) {
        if (this == null) {
            buffer.add(RuleTreeEndNode(id = END_NODE_DOMAIN_ID, index = buffer.size))
            return
        }

        val internalNodeId = RuleTreeNode.packNodeId(id, version)
        groupIds.put(id, internalNodeId)
        val isValid = validation is ValidationResult.Ok

        when (this.type) {

            is RuleNodeType.Set -> {
                val group = SetNodeGroup.create(
                    id = internalNodeId,
                    textResId = R.string.op_set,
                    textArgs = expression,
                    isValid = isValid,
                    errorResId = R.string.error_expected_nodes,
                    errorArgs = (validation as? ValidationResult.Error)?.expectedTypes?.joinToString()
                )

                val groupSize = group.nodes.size
                val groupList = ObjectArrayList<RuleTreeNode>(groupSize)

                group.nodes.createAll(level, groupList)
                left.parse(groups, groupIds)

                groups.put(internalNodeId, SetNodeGroup(groupList))
            }

            is Action -> {
                val group = ActionNodeGroup.create(
                    id = internalNodeId,
                    textResId = op?.resId() ?: throw IllegalStateException(),
                    textArgs = expression,
                    isValid = isValid,
                    errorResId = R.string.error_expected_nodes,
                    errorArgs = (validation as? ValidationResult.Error)?.expectedTypes?.joinToString()
                )

                val groupSize = group.nodes.size
                val groupList = ObjectArrayList<RuleTreeNode>(groupSize)

                group.nodes.createAll(level, groupList)
                left.parse(groups, groupIds)

                groups.put(internalNodeId, ActionNodeGroup(groupList))
            }

            is Condition -> {
                val group = ConditionNodeGroup.create(
                    id = internalNodeId,
                    conditionResId = R.string.cond_raw,
                    conditionArgs = expression,
                    isValid = isValid,
                    errorResId = R.string.error_expected_nodes,
                    errorArgs = (validation as? ValidationResult.Error)?.expectedTypes?.joinToString()
                )

                val groupSize = group.then.size + group.`else`.size
                val groupList = ObjectArrayList<RuleTreeNode>(groupSize)

                group.then.createAll(level, groupList)
                left.parse(groups, groupIds)

                group.`else`.createAll(++level, groupList)
                right.parse(groups, groupIds)

                groups.put(internalNodeId, ConditionNodeGroup(groupList))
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

    private fun ActionOp.resId(): Int = when (this) {
        ArithmeticOp.Divide -> R.string.op_divide
        ArithmeticOp.Minus -> R.string.op_minus
        ArithmeticOp.Multiply -> R.string.op_multiply
        ArithmeticOp.Plus -> R.string.op_plus
        ArithmeticOp.Mod -> R.string.op_mod
        BitwiseOp.And -> R.string.op_and
        BitwiseOp.Or -> R.string.op_or
        BitwiseOp.Shl -> R.string.op_shl
        BitwiseOp.Shr -> R.string.op_shr
        BitwiseOp.Xor -> R.string.op_xor
    }

}