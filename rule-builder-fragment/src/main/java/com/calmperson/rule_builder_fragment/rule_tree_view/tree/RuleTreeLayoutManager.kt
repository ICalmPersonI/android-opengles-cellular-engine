package com.calmperson.rule_builder_fragment.rule_tree_view.tree

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTreeUtils.getDistanceScaling
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Condition
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeTextNode

class RuleTreeLayoutManager(
    private val textMeasurer: TextMeasurer
) {

    interface TextMeasurer {
        fun measureWidth(text: String): Float
    }

    private val occupiedRows = hashSetOf<Int>()

    fun layoutTree(nodes: List<RuleTreeNode?>, verticalGap: Float, nodeMetrics: RuleTreeMetrics.NodeMetrics) {
        occupiedRows.clear()
        measureTree(nodes.iterator(), 0f, 0f, 0, verticalGap, nodeMetrics)
    }

    fun traceTree(tree: Iterator<RuleTreeNode?>, points: MutableList<Float>, lookup: Map<InstanceId, RuleTreeNode>) {
        if (!tree.hasNext()) return
        val node = tree.next() ?: return

        if (!node.isVisible) {
            traceTree(tree, points, lookup)
            return
        }

        points.add(node.x); points.add(node.y)

        if (node is Condition) {
            traceTree(tree, points, lookup)
            traceTree(tree, points, lookup)

            val elseBranch = lookup[node.elseBranchRootId]!!
            val scaleFactor = node.getDistanceScaling(to = elseBranch)
            points.add(node.x + node.width * (scaleFactor))
            points.add(elseBranch.y + elseBranch.height)

            return
        }

        points.add(node.x + node.width); points.add(node.y)

        traceTree(tree, points, lookup)

        points.add(node.x + node.width); points.add(node.y + node.height)
        points.add(node.x); points.add(node.y + node.height)
    }

    private fun measureTree(
        tree: Iterator<RuleTreeNode?>,
        xOffset: Float,
        yOffset: Float,
        row: Int,
        verticalGap: Float,
        nodeMetrics: RuleTreeMetrics.NodeMetrics,
    ) {
        occupiedRows.add(row)
        if (!tree.hasNext()) return
        val node = tree.next() ?: return

        if (!node.isVisible) {
            measureTree(tree, xOffset, yOffset, row, verticalGap, nodeMetrics)
            return
        }

        node.depth = row

        node.x = xOffset
        node.y = yOffset

        node.width = nodeMetrics.paddingStart + nodeMetrics.paddingEnd + when (node) {
            is RuleTreeTextNode -> textMeasurer.measureWidth(node.text)
            else -> nodeMetrics.defaultWidth
        }
        node.height = nodeMetrics.paddingTop + nodeMetrics.paddingBottom + nodeMetrics.defaultHeight

        node.width *= node.scaleX
        node.height *= node.scaleY

        node.centerX = node.x + node.width / 2f
        node.centerY = node.y + node.height / 2f



        if (node is Condition) {
            measureTree(tree, xOffset + node.width, yOffset, row, verticalGap, nodeMetrics)

            var nextRow = row + 1
            while (occupiedRows.contains(nextRow)) {
                nextRow++
            }

            measureTree(
                tree = tree,
                xOffset = xOffset + node.width,
                yOffset = (verticalGap + node.height) * (nextRow),
                row = nextRow,
                verticalGap = verticalGap,
                nodeMetrics = nodeMetrics
            )
            return
        }

        measureTree(tree, xOffset + node.width, yOffset, row, verticalGap, nodeMetrics)

        node.measureBounds()
    }

    private fun RuleTreeNode.measureBounds() {
        bounds[0] = x
        bounds[1] = y

        bounds[2] = x + width
        bounds[3] = y

        bounds[4] = x + width
        bounds[5] = y + height

        bounds[6] = x
        bounds[7] = y + height
    }

}