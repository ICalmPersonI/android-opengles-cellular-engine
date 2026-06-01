package com.calmperson.rule_builder_fragment.rule_tree_view.tree.parser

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
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTree
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeConditionNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.group.RuleTreeActionNodeGroup
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.group.RuleTreeConditionNodeGroup
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.group.RuleTreeNodeGroup
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.group.RuleTreeRootNodeGroup
import java.util.UUID
import kotlin.collections.set

class RuleParser(
    private val nodeMeasurer: NodeMeasurer,
    private val stringProvider: StringProvider,
    private val colorProvider: ColorProvider,
) {

    companion object {
        val ROOT_DOMAIN_ID = DomainId(UUID.randomUUID())
    }

    private val dummyTree = mutableListOf<RuleTreeNodeDummy?>()
    private val occupiedLevels = hashSetOf<Int>()


    private val tree = mutableListOf<RuleTreeNode?>()
    private val lookup = hashMapOf<InstanceId, RuleTreeNode>()
    private val groups = hashMapOf<DomainId, RuleTreeNodeGroup>()


    fun parse(rule: Rule?): RuleTree {
        dummyTree.clear()
        occupiedLevels.clear()

        tree.clear()
        lookup.clear()
        groups.clear()

        val creationResult = RuleTreeRootNodeGroup.create(
            domainId = ROOT_DOMAIN_ID,
            bodyText = stringProvider.getString(R.string.begin_root)
        )

        dummyTree.addAll(creationResult.nodes)
        groups[ROOT_DOMAIN_ID] = creationResult.group

        rule?.root.parse()

        dummyTree.iterator().buildTree(0)

        return RuleTree(tree.toList(), lookup.toMap(), groups.toMap())
    }

    private fun Node?.parse() {
        if (this == null) {
            dummyTree.add(null)
            return
        }

        val domainId = DomainId(id)

        when (this) {

            is IsIn -> {
                val result = RuleTreeConditionNodeGroup.create(
                    domainId = domainId,
                    prefixText = stringProvider.getString(R.string.begin_condition_node),
                    conditionText = stringProvider.getString(R.string.cond_is_in, arr.joinToString()),
                    thenBranchText = stringProvider.getString(R.string.then_branch),
                    elseBranchText = stringProvider.getString(R.string.else_branch)
                )

                groups[domainId] = result.group

                dummyTree.addAll(result.then)
                thenBranch.parse()

                dummyTree.addAll(result.`else`)
                elseBranch.parse()
            }

            is Equals -> {
                val result = RuleTreeConditionNodeGroup.create(
                    domainId = domainId,
                    prefixText = stringProvider.getString(R.string.begin_condition_node),
                    conditionText = stringProvider.getString(R.string.cond_equals, arg),
                    thenBranchText = stringProvider.getString(R.string.then_branch),
                    elseBranchText = stringProvider.getString(R.string.else_branch)
                )

                groups[domainId] = result.group

                dummyTree.addAll(result.then)
                thenBranch.parse()

                dummyTree.addAll(result.`else`)
                elseBranch.parse()
            }

            is Node.Action -> {
                val result = RuleTreeActionNodeGroup.create(
                    domainId = domainId,
                    text = when (this) {
                        is WithSelf -> stringProvider.getString(R.string.op_with_self)
                        is CountNeighbors -> stringProvider.getString(R.string.op_count_neighbors)
                        is SumNeighbors -> stringProvider.getString(R.string.op_sum_neighbors)
                        is PlusSelf -> stringProvider.getString(R.string.op_plus_self)
                        is Returns -> stringProvider.getString(R.string.op_returns, arg)
                        is And -> stringProvider.getString(R.string.op_and, arg)
                        is Or -> stringProvider.getString(R.string.op_or, arg)
                        is Xor -> stringProvider.getString(R.string.op_xor, arg)
                        is Shr -> stringProvider.getString(R.string.op_shr, arg)
                        is Shl -> stringProvider.getString(R.string.op_shl, arg)
                        is Not -> stringProvider.getString(R.string.op_not)
                        else -> stringProvider.getString(R.string.op_unknown)
                    }
                )

                groups[domainId] = result.group

                dummyTree.addAll(result.nodes)
                this.next.parse()
            }

            else -> dummyTree.add(null)
        }

    }

    private fun Iterator<RuleTreeNodeDummy?>.buildTree(level: Int) {
        occupiedLevels.add(level)

        if (!hasNext()) {
            tree.add(null)
            return
        }

        val dummy = next()

        if (dummy == null) {
            tree.add(null)
            return
        }

        val node = dummy.factory.create(
            level = level,
            width = nodeMeasurer.measureWidth(dummy),
            height = nodeMeasurer.measureHeight(dummy),
            backgroundColor = colorProvider.getBackgroundColor(dummy.type, dummy.domainId.value),
            onBackgroundColor = colorProvider.getOnBackgroundColor(dummy.type),
        )

        tree.add(node)
        lookup[node.instanceId] = node

        if (node is RuleTreeConditionNode) {
            buildTree(level)

            var nextLevel = level + 1
            while (occupiedLevels.contains(nextLevel)) {
                nextLevel++
            }

            buildTree(nextLevel)
            return
        }

        buildTree(level)
    }

}