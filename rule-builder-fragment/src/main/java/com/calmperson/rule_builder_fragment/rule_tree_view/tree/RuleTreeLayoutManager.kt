package com.calmperson.rule_builder_fragment.rule_tree_view.tree

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Condition
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode

class RuleTreeLayoutManager() {

    fun layoutTree(nodes: List<RuleTreeNode?>, verticalGap: Float) {
        nodes.iterator().layoutTree(0f, verticalGap)
    }

    fun traceTree(nodes: List<RuleTreeNode?>, points: MutableList<Float>, lookup: Map<InstanceId, RuleTreeNode>) {
        nodes.iterator().traceTree(points, lookup)
    }

    private fun Iterator<RuleTreeNode?>.traceTree(points: MutableList<Float>, lookup: Map<InstanceId, RuleTreeNode>) {
        if (!hasNext()) return
        val node = next() ?: return

        if (!node.isVisible) {
            traceTree(points, lookup)
            return
        }

        points.add(node.x); points.add(node.y)

        if (node is Condition) {
            traceTree(points, lookup)
            traceTree(points, lookup)

            val elseBranch = lookup.getValue(node.elseBranchRootId)
            val scaleFactor = node.getDistanceScaling(to = elseBranch)
            points.add(node.x + node.scaledWidth * (scaleFactor))
            points.add(elseBranch.y + elseBranch.scaledHeight)

            return
        }

        points.add(node.x + node.scaledWidth); points.add(node.y)

        traceTree(points, lookup)

        points.add(node.x + node.scaledWidth); points.add(node.y + node.scaledHeight)
        points.add(node.x); points.add(node.y + node.scaledHeight)
    }

    private fun Iterator<RuleTreeNode?>.layoutTree(xOffset: Float, verticalGap: Float) {
        if (!hasNext()) return
        val node = next() ?: return

        if (!node.isVisible) {
            layoutTree(xOffset, verticalGap)
            return
        }

        node.x = xOffset
        node.y = (verticalGap + node.scaledHeight) * node.scaledLevel

        if (node is Condition) {
            layoutTree(xOffset + node.scaledWidth, verticalGap)
            layoutTree(xOffset + node.scaledWidth, verticalGap)
            return
        }

        layoutTree(xOffset + node.scaledWidth, verticalGap)

        node.measureBounds()
    }

    private fun RuleTreeNode.measureBounds() {
        bounds[0] = x
        bounds[1] = y

        bounds[2] = x + scaledWidth
        bounds[3] = y

        bounds[4] = x + scaledWidth
        bounds[5] = y + scaledHeight

        bounds[6] = x
        bounds[7] = y + scaledHeight
    }

}