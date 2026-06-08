package com.calmperson.rule_registry.rule_view.tree

import com.calmperson.rule_registry.rule_view.res_managers.DrawableResCache
import com.calmperson.rule_registry.rule_view.res_managers.StringResCache
import com.calmperson.rule_registry.rule_view.tree.node.DomainId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeConditionNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode

internal class RuleTree(
    val tree: List<RuleTreeNode?>,
    val nodes: List<RuleTreeNode>,
    val groups: Map<DomainId, List<RuleTreeNode>>,
    val drawableResCache: DrawableResCache,
    val stringResCache: StringResCache
) {

    init {
        for (node in nodes) {
            if (node is RuleTreeConditionNode) {
                node.init(nodes)
            }
        }
    }



    fun applyStateFrom(from: RuleTree, domainIds: Set<DomainId>) {
        for (id in domainIds) {
            val thisGroup = groups.getValue(id)
            val fromGroup = from.groups.getValue(id)

            if (thisGroup.size != fromGroup.size) throw IllegalStateException()

            val size = thisGroup.size
            for (i in 0 until size) {
                fromGroup[i].applyTo(thisGroup[i])
            }
        }
    }

    fun findNodeAt(x: Float, y: Float): RuleTreeNode? {
        for (node in nodes) {
            if (!node.isVisible || !node.isClickable) continue
            if (RuleTreeUtils.isPointInPolygon(x, y, node.points())) return node
        }
        return null
    }

    fun getNodesByDomainIds(ids: Set<DomainId>): List<RuleTreeNode> = ids.flatMap { id -> groups.getValue(id) }

    fun copy(): RuleTree {
        val newTree = List(tree.size) { i -> tree[i]?.copy() }
        val newNodes = newTree.filterNotNull().sortedBy { it.instanceId.value }
        val newGroups = newNodes.groupBy { it.domainId }

        return RuleTree(
            tree = newTree,
            nodes = newNodes,
            groups = newGroups,
            drawableResCache = drawableResCache.copy(),
            stringResCache = stringResCache.copy()
        )
    }

}