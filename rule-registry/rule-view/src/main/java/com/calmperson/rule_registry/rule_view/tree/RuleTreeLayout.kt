package com.calmperson.rule_registry.rule_view.tree

import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeConditionNode
import com.calmperson.rule_registry.rule_view.tree.node.InstanceId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode

internal object RuleTreeLayout {

    fun Iterator<RuleTreeNode?>.traceTree(points: MutableList<Float>, lookup: Map<InstanceId, RuleTreeNode>) {
        if (!hasNext()) return
        val node = next() ?: return

        if (!node.isVisible) {
            traceTree(points, lookup)
            return
        }

        points.add(node.x); points.add(node.y)

        if (node is RuleTreeConditionNode) {
            traceTree(points, lookup)
            traceTree(points, lookup)

            val elseBranch = lookup.getValue(node.elseBranchRootId)
            val scaleFactor = node.computeExponentialLevelWeightTo(to = elseBranch)
            points.add(node.x + node.scaledWidth * scaleFactor)
            points.add(elseBranch.y + elseBranch.scaledHeight)

            return
        }

        points.add(node.x + node.scaledWidth); points.add(node.y)

        traceTree(points, lookup)

        points.add(node.x + node.scaledWidth); points.add(node.y + node.scaledHeight)
        points.add(node.x); points.add(node.y + node.scaledHeight)
    }

    fun Iterator<RuleTreeNode?>.layoutTree(xOffset: Float, verticalGap: Float, nodePadding: Float) {
        if (!hasNext()) return
        val node = next() ?: return

        if (!node.isVisible) {
            layoutTree(xOffset, verticalGap, nodePadding)
            return
        }

        node.padding = nodePadding

        node.x = xOffset
        node.y = (verticalGap + node.scaledHeight) * node.scaledLevel

        if (node is RuleTreeConditionNode) {
            layoutTree(xOffset + node.scaledWidth, verticalGap, nodePadding)
            layoutTree(xOffset + node.scaledWidth, verticalGap, nodePadding)
            return
        }

        layoutTree(xOffset + node.scaledWidth, verticalGap, nodePadding)
    }

}