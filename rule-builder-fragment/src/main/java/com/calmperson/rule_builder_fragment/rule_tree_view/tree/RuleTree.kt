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
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.creators.RuleTreeActionNodeGroupCreator
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.creators.RuleTreeConditionNodeGroupCreator
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.creators.RuleTreeRootNodeGroupCreator
import java.util.UUID
import kotlin.random.Random

class RuleTree private constructor() {

    companion object {
        private val ROOT_DOMAIN_ID = DomainId(UUID.randomUUID())
    }

    private val _nodes = mutableListOf<RuleTreeNode?>()
    val nodes: List<RuleTreeNode?>
        get() = _nodes

    private val _lookup = hashMapOf<InstanceId, RuleTreeNode>()
    val lookup: Map<InstanceId, RuleTreeNode>
        get() = _lookup

    private val _groups = hashMapOf<DomainId, MutableList<RuleTreeNode>>()
    val groups: Map<DomainId, List<RuleTreeNode>>
        get() = _groups

    constructor(rule: Rule?, context: Context) : this() {
        val result = RuleTreeRootNodeGroupCreator.create(
            domainId = ROOT_DOMAIN_ID,
            text = context.resources.getString(R.string.begin_root),
            backgroundColor = Color.rgb(
                Random.nextInt(170, 220),
                Random.nextInt(190, 240),
                Random.nextInt(210, 255),
            )
        )

        result.nodes.forEach { node ->
            _nodes.add(node)
            _lookup[node.instanceId] = node

            _groups.computeIfAbsent(node.domainId) { _ -> mutableListOf() }
            _groups[node.domainId]?.add(node)
        }

        rule?.root.parse(context, 0)
    }

    fun copy(): RuleTree {
        val rt = RuleTree()

        for (node in nodes) {
            val cpy = node?.copy()
            rt._nodes.add(cpy)

            if (cpy != null) {
                rt._lookup[cpy.instanceId] = cpy

                rt._groups.computeIfAbsent(cpy.domainId) { _ -> mutableListOf() }
                rt._groups[cpy.domainId]?.add(cpy)
            }
        }

        return rt
    }

    fun findNodeAt(x: Float, y: Float): RuleTreeNode? {
        for (node in _nodes) {
            if (node == null || !node.isVisible || !node.isClickable) continue
            if (isPointInPolygon(x, y, node.bounds)) return node
        }
        return null
    }

    private fun Node?.parse(context: Context, depth: Int) {
        if (this == null) {
            _nodes.add(null)
            return
        }

        val domainId = DomainId(id)

        when (this) {

            is IsIn -> {
                val result = RuleTreeConditionNodeGroupCreator.create(
                    domainId = domainId,
                    prefixText = context.resources.getString(R.string.begin_condition_node),
                    condition = context.resources.getString(R.string.cond_is_in, arr.joinToString()),
                    thenBranchText = context.resources.getString(R.string.then_branch),
                    elseBranchText = context.resources.getString(R.string.else_branch),
                    depth = depth,
                    backgroundColor = Color.rgb(
                        Random.nextInt(170, 220),
                        Random.nextInt(190, 240),
                        Random.nextInt(210, 255),
                    )
                )

                result.then.forEach { node ->
                    _nodes.add(node)
                    _lookup[node.instanceId] = node

                    _groups.computeIfAbsent(node.domainId) { _ -> mutableListOf() }
                    _groups[node.domainId]?.add(node)
                }
                thenBranch.parse(context, depth)

                result.`else`.forEach { node ->
                    _nodes.add(node)
                    _lookup[node.instanceId] = node

                    _groups.computeIfAbsent(node.domainId) { _ -> mutableListOf() }
                    _groups[node.domainId]?.add(node)
                }
                elseBranch.parse(context, depth)
            }

            is Equals -> {
                val result = RuleTreeConditionNodeGroupCreator.create(
                    domainId = domainId,
                    prefixText = context.resources.getString(R.string.begin_condition_node),
                    condition = context.resources.getString(R.string.cond_equals, arg),
                    thenBranchText = context.resources.getString(R.string.then_branch),
                    elseBranchText = context.resources.getString(R.string.else_branch),
                    depth = depth,
                    backgroundColor = Color.rgb(
                        Random.nextInt(170, 220),
                        Random.nextInt(190, 240),
                        Random.nextInt(210, 255),
                    )
                )

                result.then.forEach { node ->
                    _nodes.add(node)
                    _lookup[node.instanceId] = node

                    _groups.computeIfAbsent(node.domainId) { _ -> mutableListOf() }
                    _groups[node.domainId]?.add(node)
                }
                thenBranch.parse(context, depth)

                result.`else`.forEach { node ->
                    _nodes.add(node)
                    _lookup[node.instanceId] = node

                    _groups.computeIfAbsent(node.domainId) { _ -> mutableListOf() }
                    _groups[node.domainId]?.add(node)
                }
                elseBranch.parse(context, depth)
            }

            else -> {
                val result = RuleTreeActionNodeGroupCreator.create(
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
                    ),
                    depth = depth
                )

                result.nodes.forEach { node ->
                    _nodes.add(node)
                    _lookup[node.instanceId] = node

                    _groups.computeIfAbsent(node.domainId) { _ -> mutableListOf() }
                    _groups[node.domainId]?.add(node)
                }
                this.next.parse(context, depth)
            }
        }

    }


}