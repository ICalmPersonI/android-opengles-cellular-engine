package com.calmperson.rule_builder_fragment.rule_tree_view.tree

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTreeUtils.isPointInPolygon
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.group.RuleTreeNodeGroup

class RuleTree(
    val tree: List<RuleTreeNode?>,
    val lookup: Map<InstanceId, RuleTreeNode>,
    val groups: Map<DomainId, RuleTreeNodeGroup>,
) {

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
        for (node in tree) {
            if (node == null || !node.params.isVisible || !node.params.isClickable) continue
            if (isPointInPolygon(x, y, node.points)) return node
        }
        return null
    }

    fun getNodesByDomainIds(domainIds: Set<DomainId>): List<RuleTreeNode> = domainIds.asSequence()
        .mapNotNull { domainId -> groups[domainId]?.members(this) }
        .flatMap { group -> group }
        .toList()

    fun copy(): RuleTree {
        val newTree = mutableListOf<RuleTreeNode?>()
        val newLookup = hashMapOf<InstanceId, RuleTreeNode>()
        val newGroups = hashMapOf<DomainId, RuleTreeNodeGroup>()

        for (node in tree) {
            val cpy = node?.copy()
            newTree.add(cpy)

            if (cpy != null) {
                newLookup[cpy.instanceId] = cpy
            }
        }

        for ((key, value) in groups) {
            newGroups[key] = value.copy()
        }

        return RuleTree(newTree, newLookup, newGroups)
    }

}