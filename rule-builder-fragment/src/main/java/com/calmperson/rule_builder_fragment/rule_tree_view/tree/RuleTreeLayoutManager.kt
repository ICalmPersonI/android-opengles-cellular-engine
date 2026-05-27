package com.calmperson.rule_builder_fragment.rule_tree_view.tree

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Condition
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode

class RuleTreeLayoutManager() {

    fun layoutTree(nodes: List<RuleTreeNode?>, verticalGap: Float, nodeMetrics: RuleTreeMetrics.NodeMetrics) {
        nodes.iterator().layoutTree(0f, verticalGap, nodeMetrics)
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
            points.add(node.x + node.getWidth() * (scaleFactor))
            points.add(elseBranch.y + elseBranch.getHeight())

            return
        }

        points.add(node.x + node.getWidth()); points.add(node.y)

        traceTree(points, lookup)

        points.add(node.x + node.getWidth()); points.add(node.y + node.getHeight())
        points.add(node.x); points.add(node.y + node.getHeight())
    }

    private fun Iterator<RuleTreeNode?>.layoutTree(
        xOffset: Float,
        verticalGap: Float,
        nodeMetrics: RuleTreeMetrics.NodeMetrics
    ) {
        if (!hasNext()) return
        val node = next() ?: return

        if (!node.isVisible) {
            layoutTree(
                xOffset = xOffset,
                verticalGap = verticalGap,
                nodeMetrics = nodeMetrics
            )
            return
        }

        node.x = xOffset
        node.y = (verticalGap + node.getHeight()) * node.level

        node.x *= node.scaleOffsetX
        node.y *= node.scaleOffsetY

        if (node is Condition) {
            layoutTree(
                xOffset = xOffset + node.getWidth(),
                verticalGap = verticalGap,
                nodeMetrics = nodeMetrics
            )

            layoutTree(
                xOffset = xOffset + node.getWidth(),
                verticalGap = verticalGap,
                nodeMetrics = nodeMetrics,
            )
            return
        }

        layoutTree(
            xOffset = xOffset + node.getWidth(),
            verticalGap = verticalGap,
            nodeMetrics = nodeMetrics
        )

        node.measureBounds()
    }

    private fun RuleTreeNode.measureBounds() {
        bounds[0] = x
        bounds[1] = y

        bounds[2] = x + getWidth()
        bounds[3] = y

        bounds[4] = x + getWidth()
        bounds[5] = y + getHeight()

        bounds[6] = x
        bounds[7] = y + getHeight()
    }

}