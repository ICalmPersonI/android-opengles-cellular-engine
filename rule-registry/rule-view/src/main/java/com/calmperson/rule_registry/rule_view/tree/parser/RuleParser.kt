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
import com.calmperson.rule_registry.rule_view.tree.node.group.RuleTreeActionNodeGroup
import com.calmperson.rule_registry.rule_view.tree.node.group.RuleTreeConditionNodeGroup
import com.calmperson.rule_registry.rule_view.tree.node.group.RuleTreeNodeGroup
import com.calmperson.rule_registry.rule_view.tree.node.group.RuleTreeRootNodeGroup
import java.util.UUID
import kotlin.collections.set

internal class RuleParser {

    companion object {
        val ROOT_DOMAIN_ID = DomainId(UUID.randomUUID())
    }

    private val occupiedLevels = hashSetOf<Int>()


    private val tree = mutableListOf<RuleTreeNode?>()
    private val lookup = hashMapOf<InstanceId, RuleTreeNode>()
    private val groups = hashMapOf<DomainId, RuleTreeNodeGroup>()


    fun parse(rule: Rule?): RuleTree {
        occupiedLevels.clear()

        tree.clear()
        lookup.clear()
        groups.clear()

        val result = RuleTreeRootNodeGroup.create(
            domainId = ROOT_DOMAIN_ID,
            textResId = R.string.begin_root
        )

        groups[ROOT_DOMAIN_ID] = result.group
        result.nodes.createAll(0)

        rule?.root.parse(0)

        return RuleTree(tree.toList(), lookup.toMap(), groups.toMap())
    }

    private fun Node?.parse(level: Int) {
        occupiedLevels.add(level)

        if (this == null) {
            tree.add(null)
            return
        }

        val domainId = DomainId(id)

        when (this) {

            is Node.Action -> {
                val result = RuleTreeActionNodeGroup.create(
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

                groups[domainId] = result.group

                result.nodes.createAll(level)
                this.next.parse(level)
            }

            is Node.Condition -> {
                val result = RuleTreeConditionNodeGroup.create(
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

                groups[domainId] = result.group

                result.then.createAll(level)
                thenBranch.parse(level)

                val nextLevel = nextLevel(level)
                result.`else`.createAll(nextLevel)
                elseBranch.parse(nextLevel)
            }

        }

    }

    private fun List<RuleTreeNodeFactory>.createAll(level: Int) = map { factory ->
        factory.create(level)
    }.forEach { node ->
        tree.add(node)
        lookup[node.instanceId] = node
    }

    private fun nextLevel(level: Int): Int {
        var nextLevel = level + 1
        while (occupiedLevels.contains(nextLevel)) {
            nextLevel++
        }
        return nextLevel
    }

}