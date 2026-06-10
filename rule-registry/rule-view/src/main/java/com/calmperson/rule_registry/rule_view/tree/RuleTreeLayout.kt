package com.calmperson.rule_registry.rule_view.tree

import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeConditionNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode

internal object RuleTreeLayout {

    class Cursor(var index: Int) {
        fun reset() {
            index = 0
        }
    }

    fun Array<RuleTreeNode?>.traceTree(points: FloatArray, cursor: Cursor, pointsArrayCursor: Cursor) {
        if (cursor.index >= size) return

        val node = this[cursor.index++] ?: return

        if (!node.isVisible) {
            traceTree(points, cursor, pointsArrayCursor)
            return
        }

        points[pointsArrayCursor.index++] = node.x
        points[pointsArrayCursor.index++] = node.y

        if (node is RuleTreeConditionNode) {
            traceTree(points, cursor, pointsArrayCursor)
            traceTree(points, cursor, pointsArrayCursor)

            val elseBranch = node.elseBranchRoot
            val scaleFactor = node.computeExponentialLevelWeightTo(to = elseBranch)
            points[pointsArrayCursor.index++] = node.x + node.scaledWidth * scaleFactor
            points[pointsArrayCursor.index++] = elseBranch.y + elseBranch.scaledHeight

            return
        }

        points[pointsArrayCursor.index++] = node.x + node.scaledWidth
        points[pointsArrayCursor.index++] = node.y

        traceTree(points, cursor, pointsArrayCursor)

        points[pointsArrayCursor.index++] = node.x + node.scaledWidth
        points[pointsArrayCursor.index++] = node.y + node.scaledHeight

        points[pointsArrayCursor.index++] = node.x
        points[pointsArrayCursor.index++] = node.y + node.scaledHeight
    }

    fun Array<RuleTreeNode?>.layoutTree(xOffset: Float, verticalGap: Float, cursor: Cursor) {
        if (cursor.index >= size) return

        val node = this[cursor.index++] ?: return

        if (!node.isVisible) {
            layoutTree(xOffset, verticalGap, cursor)
            return
        }

        node.x = xOffset
        node.y = (verticalGap + node.scaledHeight) * node.scaledLevel

        if (node is RuleTreeConditionNode) {
            layoutTree(xOffset + node.scaledWidth, verticalGap, cursor)
            layoutTree(xOffset + node.scaledWidth, verticalGap, cursor)
            return
        }

        layoutTree(xOffset + node.scaledWidth, verticalGap, cursor)
    }


}