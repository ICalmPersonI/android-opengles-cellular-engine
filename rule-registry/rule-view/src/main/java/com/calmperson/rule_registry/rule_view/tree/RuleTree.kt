package com.calmperson.rule_registry.rule_view.tree

import com.calmperson.rule_registry.rule_view.tree.node.DomainId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeConditionNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.parser.RuleParser.alignNodesByInstanceId
import com.calmperson.rule_registry.rule_view.tree.parser.RuleParser.extractGroups

internal class RuleTree(
    val tree: Array<RuleTreeNode?>,
    val nodes: Array<RuleTreeNode>,
    val groups: Map<DomainId, List<RuleTreeNode>>
) {

    init {
        var i = 0
        while (i < nodes.size) {
            val node = nodes[i++]
            if (node is RuleTreeConditionNode) {
                node.init(nodes)
            }
        }
    }

    fun applyStateFrom(from: RuleTree, domainIds: Set<DomainId>) {
        for (id in domainIds) {
            val thisGroup = groups.getValue(id)
            val fromGroup = from.groups.getValue(id)

            if (thisGroup.size != fromGroup.size) {
                throw IllegalStateException(
                    "This group size: ${thisGroup.size} From group size: ${fromGroup.size}"
                )
            }


            val size = thisGroup.size
            for (i in 0 until size) {
                fromGroup[i].applyTo(thisGroup[i])
            }
        }
    }

    fun findNodeAt(x: Float, y: Float): RuleTreeNode? {
        var i = 0
        while (i < nodes.size) {
            val node = nodes[i++]
            if (!node.isVisible || !node.isClickable) continue
            if (RuleTreeUtils.isPointInPolygon(x, y, node.points())) return node
        }
        return null
    }

    fun getNodesByDomainIds(ids: Set<DomainId>): List<RuleTreeNode> {
        val list = mutableListOf<RuleTreeNode>()

        for (id in ids) {
            val group = groups.getValue(id)
            list.addAll(group)
        }

        return list
    }

    fun copy(): RuleTree {
        val newTree = Array(tree.size) { i -> tree[i]?.copy() }
        val newNodes = newTree.alignNodesByInstanceId(nodes.size)
        val newGroups = newNodes.extractGroups()

        return RuleTree(
            tree = newTree,
            nodes = newNodes,
            groups = newGroups
        )
    }

}