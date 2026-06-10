package com.calmperson.rule_registry.rule_view.tree.parser

import com.calmperson.resources.R
import com.calmperson.rule.And
import com.calmperson.rule.CountNeighbors
import com.calmperson.rule.Equals
import com.calmperson.rule.IsIn
import com.calmperson.rule.Node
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
import com.calmperson.rule_registry.rule_view.tree.node.DomainId
import com.calmperson.rule_registry.rule_view.tree.node.InstanceId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.group.RuleTreeActionNodeAssembler
import com.calmperson.rule_registry.rule_view.tree.node.group.RuleTreeConditionNodeGroupAssembler
import com.calmperson.rule_registry.rule_view.tree.node.group.RuleTreeRootNodeGroupAssembler
import java.util.HashMap
import java.util.UUID

internal object RuleParser {

    val ROOT_DOMAIN_ID = DomainId(UUID.randomUUID())

    private var level = 0
    private var index = 0
    private var nodeCount = 0

    private val treeBuffer = Array<RuleTreeNode?>(InstanceId.MAX_VALUE) { null }


    fun parse(rule: Rule?): RuleTree {
        rewind()
        createRoot()

        rule?.root?.parse()

        val tree = treeBuffer.copyOfRange(0, index)
        val nodes = tree.alignNodesByInstanceId(nodeCount)
        val groups = nodes.extractGroups()

        return RuleTree(
            tree = tree,
            nodes = nodes,
            groups = groups
        )
    }

    fun Array<RuleTreeNode?>.alignNodesByInstanceId(nodeCount: Int): Array<RuleTreeNode> {
        val array = arrayOfNulls<RuleTreeNode>(nodeCount)

        var i = 0
        while (i < size) {
            val node = this[i++] ?: continue
            array[node.instanceId.value] = node
        }

        @Suppress("UNCHECKED_CAST")
        return array as Array<RuleTreeNode>
    }

    @JvmStatic
    fun Array<RuleTreeNode>.extractGroups(): Map<DomainId, List<RuleTreeNode>> {
        val map = HashMap<DomainId, MutableList<RuleTreeNode>>()

        var i = 0
        while (i < size) {
            val node = this[i++]
            val domainId = node.domainId
            var list = map[domainId]
            if (list == null) {
                list = mutableListOf()
                map[domainId] = list
            }

            list.add(node)
        }

        return map
    }


    private fun rewind() {
        InstanceId.reset()
        index = 0
        level = 0
        nodeCount = 0
    }

    private fun createRoot() {
        val group = RuleTreeRootNodeGroupAssembler.assemble(
            domainId = ROOT_DOMAIN_ID,
            textResId = R.string.begin_root
        )
        group.nodes.createAll(level)
        nodeCount += group.nodes.size
    }

    private fun Node?.parse() {
        if (this == null) {
            treeBuffer[index++] = null
            return
        }

        val domainId = DomainId(id)

        when (this) {

            is Node.Action -> {
                val group = RuleTreeActionNodeAssembler.assemble(
                    domainId = domainId,
                    textResId = when (this) {
                        is WithSelf -> R.string.op_with_self
                        is CountNeighbors -> R.string.op_count_neighbors
                        is SumNeighbors -> R.string.op_sum_neighbors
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

                group.nodes.createAll(level)
                nodeCount += group.nodes.size
                next.parse()
            }

            is Node.Condition -> {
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

                group.then.createAll(level)
                nodeCount += group.then.size
                thenBranch.parse()

                group.`else`.createAll(++level)
                nodeCount += group.`else`.size
                elseBranch.parse()
            }

        }

    }

    private fun List<RuleTreeNodeFactory>.createAll(level: Int) {
        var i = 0
        while (i < size) {
            val node = this[i++].create(level)
            treeBuffer[index++] = node
        }
    }

}