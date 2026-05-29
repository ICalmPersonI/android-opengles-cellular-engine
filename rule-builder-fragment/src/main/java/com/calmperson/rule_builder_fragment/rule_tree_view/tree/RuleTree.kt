package com.calmperson.rule_builder_fragment.rule_tree_view.tree

import android.graphics.Color
import androidx.annotation.StringRes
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


    interface NodeMeasurer {
        fun measureWidth(text: String? = null): Float
        fun measureHeight(text: String? = null): Float
    }
    
    interface StringResProvider {
        fun getString(@StringRes resId: Int): String
        fun getString(@StringRes resId: Int, vararg formatArgs: Any): String
    }

    fun interface NodeFactory {
        fun create(width: Float, height: Float, padding: Float, level: Float): RuleTreeNode
    }

    class NodeDummy(val text: String? = null, val factory: NodeFactory)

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

    constructor(rule: Rule?, stringResProvider: StringResProvider, nodeMeasurer: NodeMeasurer, nodePadding: Float) : this() {
        val result = RuleTreeRootNodeGroup.create(
            domainId = ROOT_DOMAIN_ID,
            text = stringResProvider.getString(R.string.begin_root),
            backgroundColor = Color.rgb(
                Random.nextInt(170, 220),
                Random.nextInt(190, 240),
                Random.nextInt(210, 255),
            )
        )

        treeDummy.addAll(result.nodes)
        _groups[ROOT_DOMAIN_ID] = result.group

        rule?.root.parse(stringResProvider)

        occupiedLevels.clear()
        treeDummy.iterator().buildTree(0, nodeMeasurer, nodePadding)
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

    fun applyStateFrom(from: RuleTree, domainIds: Set<DomainId>) {
        for (id in domainIds) {
            val thisGroup = groups.getValue(id).members.map(lookup::getValue)
            val fromGroup = from.groups.getValue(id).members.map(from.lookup::getValue)

            if (thisGroup.size != fromGroup.size) throw IllegalStateException()

            val size = thisGroup.size
            for (i in 0 until size) {
                fromGroup[i].applyTo(thisGroup[i])
            }
        }
    }


    fun findNodeAt(x: Float, y: Float): RuleTreeNode? {
        for (node in _tree) {
            if (node == null || !node.isVisible || !node.isClickable) continue
            if (isPointInPolygon(x, y, node.points)) return node
        }
        return null
    }

    fun getNodesByDomainIds(domainIds: Set<DomainId>): List<RuleTreeNode> = domainIds.asSequence()
        .mapNotNull { domainId -> groups[domainId]?.members(this) }
        .flatMap { group -> group }
        .toList()

    private fun Node?.parse(stringResProvider: StringResProvider) {
        if (this == null) {
            treeDummy.add(null)
            return
        }

        val domainId = DomainId(id)

        when (this) {

            is IsIn -> {
                val result = RuleTreeConditionNodeGroup.create(
                    domainId = domainId,
                    prefixText = stringResProvider.getString(R.string.begin_condition_node),
                    conditionText = stringResProvider.getString(R.string.cond_is_in, arr.joinToString()),
                    thenBranchText = stringResProvider.getString(R.string.then_branch),
                    elseBranchText = stringResProvider.getString(R.string.else_branch),
                    backgroundColor = Color.rgb(
                        Random.nextInt(170, 220),
                        Random.nextInt(190, 240),
                        Random.nextInt(210, 255),
                    )
                )

                _groups[domainId] = result.group

                treeDummy.addAll(result.then)
                thenBranch.parse(stringResProvider)

                treeDummy.addAll(result.`else`)
                elseBranch.parse(stringResProvider)
            }

            is Equals -> {
                val result = RuleTreeConditionNodeGroup.create(
                    domainId = domainId,
                    prefixText = stringResProvider.getString(R.string.begin_condition_node),
                    conditionText = stringResProvider.getString(R.string.cond_equals, arg),
                    thenBranchText = stringResProvider.getString(R.string.then_branch),
                    elseBranchText = stringResProvider.getString(R.string.else_branch),
                    backgroundColor = Color.rgb(
                        Random.nextInt(170, 220),
                        Random.nextInt(190, 240),
                        Random.nextInt(210, 255),
                    )
                )

                _groups[domainId] = result.group

                treeDummy.addAll(result.then)
                thenBranch.parse(stringResProvider)

                treeDummy.addAll(result.`else`)
                elseBranch.parse(stringResProvider)
            }

            is Node.Action -> {
                val result = RuleTreeActionNodeGroup.create(
                    domainId = domainId,
                    text = when (this) {
                        is WithSelf -> stringResProvider.getString(R.string.op_with_self)
                        is CountNeighbors -> stringResProvider.getString(R.string.op_count_neighbors)
                        is SumNeighbors -> stringResProvider.getString(R.string.op_sum_neighbors)
                        is PlusSelf -> stringResProvider.getString(R.string.op_plus_self)
                        is Returns -> stringResProvider.getString(R.string.op_returns, arg)
                        is And -> stringResProvider.getString(R.string.op_and, arg)
                        is Or -> stringResProvider.getString(R.string.op_or, arg)
                        is Xor -> stringResProvider.getString(R.string.op_xor, arg)
                        is Shr -> stringResProvider.getString(R.string.op_shr, arg)
                        is Shl -> stringResProvider.getString(R.string.op_shl, arg)
                        is Not -> stringResProvider.getString(R.string.op_not)
                        else -> stringResProvider.getString(R.string.op_unknown)
                    },
                    backgroundColor = Color.rgb(
                        Random.nextInt(170, 220),
                        Random.nextInt(190, 240),
                        Random.nextInt(210, 255),
                    )
                )

                _groups[domainId] = result.group

                treeDummy.addAll(result.nodes)
                this.next.parse(stringResProvider)
            }

            else -> treeDummy.add(null)
        }

    }

    private fun Iterator<NodeDummy?>.buildTree(level: Int, nodeMeasurer: NodeMeasurer, nodePadding: Float) {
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

        val node = dummy.factory.create(
            width = nodeMeasurer.measureWidth(dummy.text),
            height = nodeMeasurer.measureHeight(dummy.text),
            padding = nodePadding,
            level = level.toFloat()
        )

        _tree.add(node)
        _lookup[node.instanceId] = node

        if (node is Condition) {
            buildTree(level, nodeMeasurer, nodePadding)

            var nextLevel = level + 1
            while (occupiedLevels.contains(nextLevel)) {
                nextLevel++
            }

            buildTree(nextLevel, nodeMeasurer, nodePadding)
            return
        }

        buildTree(level, nodeMeasurer, nodePadding)
    }

}