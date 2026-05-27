package com.calmperson.rule_builder_fragment.rule_tree_view.tree

import android.content.Context
import android.graphics.Color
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
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTreeUtils.isPointInPolygon
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Condition
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.creators.RuleTreeActionNodeGroup
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.creators.RuleTreeConditionNodeGroup
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.creators.RuleTreeNodeGroup
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.creators.RuleTreeRootNodeGroup
import java.util.UUID
import kotlin.random.Random

class RuleTree private constructor() {

    interface TextMeasurer {
        fun measureWidth(text: String): Float
    }

    fun interface NodeFactory {
        fun create(
            level: Int,
            width: Float, height: Float
        ): RuleTreeNode
    }

    class NodeDummy(
        val text: String? = null,
        val factory: NodeFactory
    )

    companion object {
        private val ROOT_DOMAIN_ID = DomainId(UUID.randomUUID())
    }

    private val treeDummy = mutableListOf<NodeDummy?>()

    private val _tree = mutableListOf<RuleTreeNode?>()
    val tree: List<RuleTreeNode?>
        get() = _tree

    private val _lookup = hashMapOf<InstanceId, RuleTreeNode>()
    val lookup: Map<InstanceId, RuleTreeNode>
        get() = _lookup

    private val _groups = linkedMapOf<DomainId, RuleTreeNodeGroup>()
    val groups: Map<DomainId, RuleTreeNodeGroup>
        get() = _groups


    private val occupiedLevels = hashSetOf<Int>()

    constructor(
        rule: Rule?, context: Context,
        treeMetrics: RuleTreeMetrics,
        textMeasurer: TextMeasurer
    ) : this() {
        val result = RuleTreeRootNodeGroup.create(
            domainId = ROOT_DOMAIN_ID,
            text = context.resources.getString(R.string.begin_root),
            backgroundColor = Color.rgb(
                Random.nextInt(170, 220),
                Random.nextInt(190, 240),
                Random.nextInt(210, 255),
            )
        )

        treeDummy.addAll(result.nodes)
        _groups[ROOT_DOMAIN_ID] = result.group

        rule?.root.parse(context)

        occupiedLevels.clear()
        treeDummy.iterator().buildTree(0, treeMetrics.nodeMetrics, textMeasurer)
    }

    fun copy(): RuleTree {
        val rt = RuleTree()

        for (node in tree) {
            val cpy = node?.copy()
            rt._tree.add(cpy)

            if (cpy != null) {
                rt._lookup[cpy.instanceId] = cpy
            }
        }

        for ((key, value) in _groups) {
            rt._groups[key] = value.copy(rt._lookup)
        }

        return rt
    }

    fun findNodeAt(x: Float, y: Float): RuleTreeNode? {
        for (node in _tree) {
            if (node == null || !node.isVisible || !node.isClickable) continue
            if (isPointInPolygon(x, y, node.bounds)) return node
        }
        return null
    }

    private fun Node?.parse(context: Context) {
        if (this == null) {
            treeDummy.add(null)
            return
        }

        val domainId = DomainId(id)

        when (this) {

            is IsIn -> {
                val result = RuleTreeConditionNodeGroup.create(
                    domainId = domainId,
                    prefixText = context.resources.getString(R.string.begin_condition_node),
                    conditionText = context.resources.getString(R.string.cond_is_in, arr.joinToString()),
                    thenBranchText = context.resources.getString(R.string.then_branch),
                    elseBranchText = context.resources.getString(R.string.else_branch),
                    backgroundColor = Color.rgb(
                        Random.nextInt(170, 220),
                        Random.nextInt(190, 240),
                        Random.nextInt(210, 255),
                    )
                )

                _groups[domainId] = result.group

                treeDummy.addAll(result.then)
                thenBranch.parse(context)

                treeDummy.addAll(result.`else`)
                elseBranch.parse(context)
            }

            is Equals -> {
                val result = RuleTreeConditionNodeGroup.create(
                    domainId = domainId,
                    prefixText = context.resources.getString(R.string.begin_condition_node),
                    conditionText = context.resources.getString(R.string.cond_equals, arg),
                    thenBranchText = context.resources.getString(R.string.then_branch),
                    elseBranchText = context.resources.getString(R.string.else_branch),
                    backgroundColor = Color.rgb(
                        Random.nextInt(170, 220),
                        Random.nextInt(190, 240),
                        Random.nextInt(210, 255),
                    )
                )

                _groups[domainId] = result.group

                treeDummy.addAll(result.then)
                thenBranch.parse(context)

                treeDummy.addAll(result.`else`)
                elseBranch.parse(context)
            }

            is Node.Action -> {
                val result = RuleTreeActionNodeGroup.create(
                    domainId = domainId,
                    text = when (this) {
                        is WithSelf -> context.resources.getString(R.string.op_with_self)
                        is CountNeighbors -> context.resources.getString(R.string.op_count_neighbors)
                        is SumNeighbors -> context.resources.getString(R.string.op_sum_neighbors)
                        is PlusSelf -> context.resources.getString(R.string.op_plus_self)
                        is Returns -> context.resources.getString(R.string.op_returns, arg)
                        is And -> context.resources.getString(R.string.op_and, arg)
                        is Or -> context.resources.getString(R.string.op_or, arg)
                        is Xor -> context.resources.getString(R.string.op_xor, arg)
                        is Shr -> context.resources.getString(R.string.op_shr, arg)
                        is Shl -> context.resources.getString(R.string.op_shl, arg)
                        is Not -> context.resources.getString(R.string.op_not)
                        else -> context.resources.getString(R.string.op_unknown)
                    },
                    backgroundColor = Color.rgb(
                        Random.nextInt(170, 220),
                        Random.nextInt(190, 240),
                        Random.nextInt(210, 255),
                    )
                )

                _groups[domainId] = result.group

                treeDummy.addAll(result.nodes)
                this.next.parse(context)
            }

            else -> treeDummy.add(null)
        }

    }

    private fun Iterator<NodeDummy?>.buildTree(
        level: Int,
        nodeMetrics: RuleTreeMetrics.NodeMetrics,
        textMeasurer: TextMeasurer
    ) {
        occupiedLevels.add(level)

        if (!hasNext()) {
            _tree.add(null)
            return
        }

        val dummy = next()

        if (dummy == null) {
            _tree.add(null)
            return
        }

        val width = nodeMetrics.paddingStart + nodeMetrics.paddingEnd + (dummy.text?.let { textMeasurer.measureWidth(it) } ?: nodeMetrics.defaultWidth)
        val height = nodeMetrics.paddingTop + nodeMetrics.paddingBottom + nodeMetrics.defaultHeight

        val node = dummy.factory.create(
            level = level,
            width = width,
            height = height
        )

        _tree.add(node)
        _lookup[node.instanceId] = node

        if (node is Condition) {
            buildTree(level, nodeMetrics, textMeasurer)

            var nextLevel = level + 1
            while (occupiedLevels.contains(nextLevel)) {
                nextLevel++
            }

            buildTree(nextLevel, nodeMetrics, textMeasurer)
            return
        }

        buildTree(level, nodeMetrics, textMeasurer)
    }

}