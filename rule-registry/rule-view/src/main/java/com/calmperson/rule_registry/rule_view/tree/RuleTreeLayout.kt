package com.calmperson.rule_registry.rule_view.tree

import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeConditionNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeEndNode
import it.unimi.dsi.fastutil.floats.FloatArrayList

internal object RuleTreeLayout {

    fun RuleTree.Iterator.traceTree(points: FloatArrayList) {
        if (!hasNext()) return

        val node = next()
        if (node is RuleTreeEndNode) return

        if (!node.isVisible) {
            traceTree(points)
            return
        }

        points.add(node.x); points.add(node.y)

        if (node is RuleTreeConditionNode) {
            traceTree(points)
            traceTree(points)

            val elseBranch = node.elseBranchRoot
            val scaleFactor = node.computeExponentialLevelWeightTo(to = elseBranch)
            points.add(node.x + node.scaledWidth * scaleFactor)
            points.add(elseBranch.y + elseBranch.scaledHeight)

            return
        }

        points.add(node.x + node.scaledWidth); points.add(node.y)

        traceTree(points)

        points.add(node.x + node.scaledWidth); points.add(node.y + node.scaledHeight)
        points.add(node.x);points.add(node.y + node.scaledHeight)
    }

    fun RuleTree.Iterator.layoutTree(xOffset: Float, verticalGap: Float) {
        if (!hasNext()) return

        val node = next()
        if (node is RuleTreeEndNode) return

        if (!node.isVisible) {
            layoutTree(xOffset, verticalGap)
            return
        }

        node.x = xOffset
        node.y = (verticalGap + node.scaledHeight) * node.scaledLevel

        if (node is RuleTreeConditionNode) {
            layoutTree(xOffset + node.scaledWidth, verticalGap)
            layoutTree(xOffset + node.scaledWidth, verticalGap)
            return
        }

        layoutTree(xOffset + node.scaledWidth, verticalGap)
    }


}