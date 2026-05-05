package com.calmperson.rule_builder_fragment.rule_tree_view

import com.calmperson.rule_builder_fragment.rule_tree_view.RuleTreeUtils.getDistanceScaling

class RuleTreeLayoutManager(
    private val textMeasurer: TextMeasurer
) {

    interface TextMeasurer {
        fun measureWidth(text: String): Float
    }

    private val occupiedRows = hashSetOf<Int>()

    fun layoutTree(root: RuleTreeNode, verticalGap: Float, nodeMetrics: RuleTreeMetrics.NodeMetrics) {
        occupiedRows.clear()
        measureTree(root, 0f, 0f, 0, verticalGap, nodeMetrics)
    }

    fun traceTree(node: RuleTreeNode?, points: MutableList<Float>) {
        if (node == null) return

        if (node is RuleTreeNodeGroup) {
            traceTree(node.subTree, points)
            return
        }

        if (!node.isVisible) {
            traceTree(node.next, points)
            return
        }

        points.add(node.x); points.add(node.y)

        if (node is RuleTreeConditionNodeGroup.Body.Condition) {
            traceTree(node.thenBranch, points)
            traceTree(node.elseBranch, points)

            val scaleFactor = node.getDistanceScaling(to = node.elseBranch)
            points.add(node.x + node.width * (scaleFactor))
            points.add(node.elseBranch.y + node.elseBranch.height)
            return
        }

        points.add(node.x + node.width); points.add(node.y)

        traceTree(node.next, points)

        points.add(node.x + node.width); points.add(node.y + node.height)
        points.add(node.x); points.add(node.y + node.height)
    }

    private fun measureTree(
        node: RuleTreeNode?,
        xOffset: Float,
        yOffset: Float,
        row: Int,
        verticalGap: Float,
        nodeMetrics: RuleTreeMetrics.NodeMetrics,
    ) {
        if (node == null) return
        occupiedRows.add(row)

        if (node is RuleTreeNodeGroup) {
            measureTree(node.subTree, xOffset, yOffset, row, verticalGap, nodeMetrics)
            return
        }

        if (!node.isVisible) {
            measureTree(node.next, xOffset, yOffset, row, verticalGap, nodeMetrics)
            return
        }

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

        node.depth = row


        if (node is RuleTreeConditionNodeGroup.Body.Condition) {
            measureTree(node.thenBranch, xOffset + node.width, yOffset, row, verticalGap, nodeMetrics)

            var nextRow = row
            while (occupiedRows.contains(nextRow)) {
                nextRow++
            }
            measureTree(
                node = node.elseBranch,
                xOffset = xOffset + node.width,
                yOffset = (verticalGap + node.height) * nextRow,
                row = nextRow,
                verticalGap = verticalGap,
                nodeMetrics = nodeMetrics
            )
            return
        }

        measureTree(node.next, xOffset + node.width, yOffset, row, verticalGap, nodeMetrics)

        node.measureBounds()
    }

    private fun RuleTreeNode.measureBounds() = if (this is RuleTreeConditionNodeGroup.Body) {
        bounds[0] = x
        bounds[1] = y

        bounds[2] = condition.thenBranch.x + condition.thenBranch.width
        bounds[3] = condition.thenBranch.y

        bounds[4] = condition.thenBranch.x + condition.thenBranch.width
        bounds[5] = condition.thenBranch.y + condition.thenBranch.height

        bounds[6] = condition.thenBranch.x
        bounds[7] = condition.thenBranch.y + condition.thenBranch.height

        bounds[8] = condition.elseBranch.x
        bounds[9] = condition.elseBranch.y

        bounds[10] = condition.elseBranch.x + condition.elseBranch.width
        bounds[11] = condition.elseBranch.y

        bounds[12] = condition.elseBranch.x + condition.elseBranch.width
        bounds[13] = condition.elseBranch.y + condition.elseBranch.height

        bounds[14] = condition.elseBranch.x
        bounds[15] = condition.elseBranch.y + condition.elseBranch.height

        val scaleFactor = getDistanceScaling(to = condition.elseBranch)
        bounds[16] = condition.x + condition.width * (scaleFactor)
        bounds[17] = condition.elseBranch.y + condition.elseBranch.height

        bounds[18] = condition.x
        bounds[19] = condition.y + height

        bounds[20] = x
        bounds[21] = y + height

        bounds[22] = x
        bounds[23] = y

    } else {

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