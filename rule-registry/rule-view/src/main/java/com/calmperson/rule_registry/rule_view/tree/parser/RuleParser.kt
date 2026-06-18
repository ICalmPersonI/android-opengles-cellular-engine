package com.calmperson.rule_registry.rule_view.tree.parser

import com.calmperson.resources.R
import com.calmperson.rule.And
import com.calmperson.rule.CountNeighbors
import com.calmperson.rule.Equals
import com.calmperson.rule.IsIn
import com.calmperson.rule.RuleNode
import com.calmperson.rule.Not
import com.calmperson.rule.Or
import com.calmperson.rule.PlusSelf
import com.calmperson.rule.Returns
import com.calmperson.rule.Rule
import com.calmperson.rule.Shl
import com.calmperson.rule.Shr
import com.calmperson.rule.SumNeighbors
import com.calmperson.rule.WithSelf
import com.calmperson.rule.Xor
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeEndNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.group.RuleTreeActionNodeAssembler
import com.calmperson.rule_registry.rule_view.tree.node.group.RuleTreeConditionNodeGroupAssembler
import com.calmperson.rule_registry.rule_view.tree.node.group.RuleTreeRootNodeGroupAssembler
import it.unimi.dsi.fastutil.longs.Long2ObjectMap
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import it.unimi.dsi.fastutil.objects.ObjectList

internal object RuleParser {

    private const val ROOT_DOMAIN_ID = -1L
    private const val END_NODE_DOMAIN_ID = -2L

    private var level = 0

    private val buffer = ObjectArrayList<RuleTreeNode>()

    fun parse(rule: Rule?): RuleTree {
        buffer.clear()
        level = 0

        val groups = Long2ObjectOpenHashMap<ObjectArrayList<RuleTreeNode>>((rule?.nodeCount ?: 0) + 1)
        createRoot(groups)
        rule?.root?.parse(groups)

        @Suppress("UNCHECKED_CAST")
        return RuleTree(
            nodes = ObjectArrayList(buffer),
            groups = groups as Long2ObjectMap<ObjectList<RuleTreeNode>>
        )
    }

    private fun createRoot(groups: Long2ObjectMap<ObjectArrayList<RuleTreeNode>>) {
        val group = RuleTreeRootNodeGroupAssembler.assemble(
            domainId = ROOT_DOMAIN_ID,
            textResId = R.string.begin_root
        )

        val groupSize = group.nodes.size
        val groupList = ObjectArrayList<RuleTreeNode>(groupSize)
        groups.put(ROOT_DOMAIN_ID, groupList)

        group.nodes.createAll(level, groupList)
    }

    private fun RuleNode?.parse(groups: Long2ObjectMap<ObjectArrayList<RuleTreeNode>>) {
        if (this == null) {
            buffer.add(RuleTreeEndNode(domainId = END_NODE_DOMAIN_ID, index = buffer.size))
            return
        }

        val domainId = id
        when (this) {

            is RuleNode.Initialization -> {
                val group = RuleTreeActionNodeAssembler.assemble(
                    domainId = domainId,
                    textResId = when (this) {
                        is WithSelf -> R.string.op_with_self
                        is CountNeighbors -> R.string.op_count_neighbors
                        is SumNeighbors -> R.string.op_sum_neighbors
                    },
                    textArgs = null
                )

                val groupSize = group.nodes.size
                val groupList = ObjectArrayList<RuleTreeNode>(groupSize)
                groups.put(domainId, groupList)

                group.nodes.createAll(level, groupList)
                next.parse(groups)
            }

            is RuleNode.Action -> {
                val group = RuleTreeActionNodeAssembler.assemble(
                    domainId = domainId,
                    textResId = when (this) {
                        is PlusSelf -> R.string.op_plus_self
                        is Returns -> R.string.op_returns
                        is And -> R.string.op_and
                        is Or -> R.string.op_or
                        is Xor -> R.string.op_xor
                        is Shr -> R.string.op_shr
                        is Shl -> R.string.op_shl
                        is Not -> R.string.op_not
                    },
                    textArgs = when (this) {
                        is Returns -> arg
                        is And -> arg
                        is Or -> arg
                        is Xor -> arg
                        is Shr -> arg
                        is Shl -> arg
                        else -> null
                    }
                )

                val groupSize = group.nodes.size
                val groupList = ObjectArrayList<RuleTreeNode>(groupSize)
                groups.put(domainId, groupList)

                group.nodes.createAll(level, groupList)
                next.parse(groups)
            }

            is RuleNode.Condition -> {
                val group = RuleTreeConditionNodeGroupAssembler.assemble(
                    domainId = domainId,
                    conditionResId = when(this) {
                        is Equals -> R.string.cond_equals
                        is IsIn -> R.string.cond_is_in
                    },
                    conditionArgs = when (this) {
                        is Equals -> arg
                        is IsIn -> args.joinToString()
                    }
                )

                val groupSize = group.then.size + group.`else`.size
                val groupList = ObjectArrayList<RuleTreeNode>(groupSize)
                groups.put(domainId, groupList)

                group.then.createAll(level, groupList)
                thenBranch.parse(groups)

                group.`else`.createAll(++level, groupList)
                elseBranch.parse(groups)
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