package com.calmperson.rule_registry.rule_view.tree

import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeConditionNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeEndNode
import it.unimi.dsi.fastutil.floats.FloatArrayList

internal object RuleTreeLayout {

    fun RuleTree.Iterator.traceTree(points: FloatArrayList) {
        if (!hasNext()) return

        val node = next()
        if (node is RuleTreeEndNode) return

        if (node.targetHeight == 0f || node.targetWidth == 0f) {
            if (node is RuleTreeConditionNode) {
                traceTree(points)
                traceTree(points)
            } else {
                traceTree(points)
            }
            return
        }

        points.add(node.x); points.add(node.y)

        if (node is RuleTreeConditionNode) {
            traceTree(points)
            traceTree(points)

            val elseBranch = node.elseBranchRoot
            val scaleFactor = node.computeExponentialLevelWeightTo(to = elseBranch)
            points.add(node.x + node.targetWidth * scaleFactor)
            points.add(elseBranch.y + elseBranch.targetHeight)

            return
        }

        points.add(node.x + node.targetWidth); points.add(node.y)

        traceTree(points)

        points.add(node.x + node.targetWidth); points.add(node.y + node.targetHeight)
        points.add(node.x);points.add(node.y + node.targetHeight)
    }

    fun RuleTree.Iterator.layoutTree(xOffset: Float, verticalGap: Float) {
        if (!hasNext()) return

        val node = next()
        if (node is RuleTreeEndNode) return

        node.x = xOffset
        node.y = (verticalGap + node.targetHeight) * node.scaledLevel

        if (node is RuleTreeConditionNode) {
            layoutTree(xOffset + node.targetWidth, verticalGap)
            layoutTree(xOffset + node.targetWidth, verticalGap)
            return
        }

        layoutTree(xOffset + node.targetWidth, verticalGap)
    }


}