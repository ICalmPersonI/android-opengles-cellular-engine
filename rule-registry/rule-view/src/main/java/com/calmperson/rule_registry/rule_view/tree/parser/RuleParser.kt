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
import com.calmperson.rule.nextId
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.node.DomainId
import com.calmperson.rule_registry.rule_view.tree.node.InstanceId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.group.RuleTreeActionNodeAssembler
import com.calmperson.rule_registry.rule_view.tree.node.group.RuleTreeConditionNodeGroupAssembler
import com.calmperson.rule_registry.rule_view.tree.node.group.RuleTreeRootNodeGroupAssembler
import it.unimi.dsi.fastutil.longs.Long2ObjectMap
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import it.unimi.dsi.fastutil.objects.ObjectList

internal object RuleParser {

    val ROOT_DOMAIN_ID = DomainId(nextId())

    private var level = 0
    private var bufferIndex = 0
    private var createdNodes = 0

    private val treeBuffer = Array<RuleTreeNode?>(InstanceId.MAX_VALUE) { null }


    fun parse(rule: Rule?): RuleTree {
        rewind()

        val groups = Long2ObjectOpenHashMap<ObjectArrayList<RuleTreeNode>>((rule?.nodeCount ?: 0) + 1)
        createRoot(groups)
        rule?.root?.parse(groups)

        val tree = treeBuffer.copyOfRange(0, bufferIndex)
        val nodes = tree.alignNodesByInstanceId(createdNodes)

        @Suppress("UNCHECKED_CAST")
        return RuleTree(
            tree = tree,
            nodes = nodes,
            groups = groups as Long2ObjectMap<ObjectList<RuleTreeNode>>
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


    private fun rewind() {
        InstanceId.reset()
        bufferIndex = 0
        level = 0
        createdNodes = 0
    }

    private fun createRoot(groups: Long2ObjectMap<ObjectArrayList<RuleTreeNode>>) {
        val group = RuleTreeRootNodeGroupAssembler.assemble(
            domainId = ROOT_DOMAIN_ID,
            textResId = R.string.begin_root
        )

        val groupSize = group.nodes.size
        val groupList = ObjectArrayList<RuleTreeNode>(groupSize)
        groups.put(ROOT_DOMAIN_ID.value, groupList)

        group.nodes.createAll(level, groupList)

        createdNodes += groupSize
    }

    private fun Node?.parse(groups: Long2ObjectMap<ObjectArrayList<RuleTreeNode>>) {
        if (this == null) {
            treeBuffer[bufferIndex++] = null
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

                val groupSize = group.nodes.size
                val groupList = ObjectArrayList<RuleTreeNode>(groupSize)
                groups.put(id, groupList)

                group.nodes.createAll(level, groupList)
                next.parse(groups)

                createdNodes += groupSize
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

                val groupSize = group.then.size + group.`else`.size
                val groupList = ObjectArrayList<RuleTreeNode>(groupSize)
                groups.put(id, groupList)

                group.then.createAll(level, groupList)
                thenBranch.parse(groups)

                group.`else`.createAll(++level, groupList)
                elseBranch.parse(groups)

                createdNodes += groupSize

            }

        }

    }

    private fun List<RuleTreeNodeFactory>.createAll(level: Int, group: ObjectArrayList<RuleTreeNode>) {
        var i = 0
        while (i < size) {
            val node = this[i++].create(level)
            treeBuffer[bufferIndex++] = node
            group.add(node)
        }
    }

}