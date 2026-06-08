package com.calmperson.rule_registry.rule_view.tree.parser

import android.content.Context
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
import com.calmperson.rule_registry.rule_view.res_managers.DrawableResCache
import com.calmperson.rule_registry.rule_view.res_managers.StringResCache
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.node.DomainId
import com.calmperson.rule_registry.rule_view.tree.node.InstanceId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.group.RuleTreeActionNodeAssembler
import com.calmperson.rule_registry.rule_view.tree.node.group.RuleTreeConditionNodeGroupAssembler
import com.calmperson.rule_registry.rule_view.tree.node.group.RuleTreeRootNodeGroupAssembler
import java.util.UUID

internal class RuleParser {

    companion object {
        val ROOT_DOMAIN_ID = DomainId(UUID.randomUUID())
    }

    private val occupiedLevels = hashSetOf<Int>()

    private val tree = mutableListOf<RuleTreeNode?>()

    fun parse(rule: Rule?, context: Context): RuleTree {
        occupiedLevels.clear()
        tree.clear()
        InstanceId.reset()

        val group = RuleTreeRootNodeGroupAssembler.assemble(
            domainId = ROOT_DOMAIN_ID,
            textResId = R.string.begin_root
        )
        group.nodes.createAll(0)

        rule?.root.parse(0)

        val nodes = tree.filterNotNull().sortedBy { it.instanceId.value }
        val groups = nodes.groupBy { it.domainId }

        return RuleTree(
            tree = tree.toList(),
            nodes = nodes,
            groups = groups,
            drawableResCache = DrawableResCache(context, nodes.size),
            stringResCache = StringResCache(context, nodes.size)
        )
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
                this.next.parse(level)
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
                thenBranch.parse(level)

                val nextLevel = nextLevel(level)
                group.`else`.createAll(nextLevel)
                elseBranch.parse(nextLevel)
            }

        }

    }

    private fun List<RuleTreeNodeFactory>.createAll(level: Int) {
        for (factory in this) {
            val node = factory.create(level)
            tree.add(node)
        }
    }

    private fun nextLevel(level: Int): Int {
        var nextLevel = level + 1
        while (occupiedLevels.contains(nextLevel)) {
            nextLevel++
        }
        return nextLevel
    }

}