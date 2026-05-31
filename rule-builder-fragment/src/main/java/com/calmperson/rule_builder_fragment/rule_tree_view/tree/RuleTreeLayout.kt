package com.calmperson.rule_builder_fragment.rule_tree_view.tree

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.ConditionNodeBody
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode

object RuleTreeLayout {

    fun Iterator<RuleTreeNode?>.traceTree(points: MutableList<Float>, lookup: Map<InstanceId, RuleTreeNode>) {
        if (!hasNext()) return
        val node = next() ?: return

        if (!node.params.isVisible) {
            traceTree(points, lookup)
            return
        }

        points.add(node.params.x); points.add(node.params.y)

        if (node is ConditionNodeBody) {
            traceTree(points, lookup)
            traceTree(points, lookup)

            val elseBranch = lookup.getValue(node.elseBranchRootId)
            val scaleFactor = node.getDistanceScaling(to = elseBranch)
            points.add(node.params.x + node.scaledWidth * scaleFactor)
            points.add(elseBranch.params.y + elseBranch.scaledHeight)

            return
        }

        points.add(node.params.x + node.scaledWidth); points.add(node.params.y)

        traceTree(points, lookup)

        points.add(node.params.x + node.scaledWidth); points.add(node.params.y + node.scaledHeight)
        points.add(node.params.x); points.add(node.params.y + node.scaledHeight)
    }

    fun Iterator<RuleTreeNode?>.layoutTree(xOffset: Float, verticalGap: Float, nodePadding: Float) {
        if (!hasNext()) return
        val node = next() ?: return

        if (!node.params.isVisible) {
            layoutTree(xOffset, verticalGap, nodePadding)
            return
        }

        node.params.padding = nodePadding

        node.params.x = xOffset
        node.params.y = (verticalGap + node.scaledHeight) * node.scaledLevel

        if (node is ConditionNodeBody) {
            layoutTree(xOffset + node.scaledWidth, verticalGap, nodePadding)
            layoutTree(xOffset + node.scaledWidth, verticalGap, nodePadding)
            return
        }

        layoutTree(xOffset + node.scaledWidth, verticalGap, nodePadding)

        node.measure()
    }

    private fun RuleTreeNode.measure() {
        points[0] = params.x
        points[1] = params.y

        points[2] = params.x + scaledWidth
        points[3] = params.y

        points[4] = params.x + scaledWidth
        points[5] = params.y + scaledHeight

        points[6] = params.x
        points[7] = params.y + scaledHeight
    }

}