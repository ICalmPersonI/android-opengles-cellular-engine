package com.calmperson.rule_registry.rule_view

import android.text.TextPaint
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode.Companion.NO_RES

internal class NodeMeasurer(val textPaint: TextPaint) {

    fun measureNodes(ruleTree: RuleTree, defaultNodeWidth: Float, nodeHeight: Float, nodePadding: Float) {
        val size = ruleTree.nodes.size
        var i = 0

        while (i < size) {
            val node = ruleTree.nodes[i++]
            node.padding = nodePadding

            node.textWidth = if (node.textResId != NO_RES) {
                val text = ruleTree.stringResCache.getString(node.instanceId.value, node.textResId, node.textArgs)
                textPaint.measureText(text)
            } else 0f

            node.width = if (node.textWidth == 0f) defaultNodeWidth else node.textWidth
            node.height = nodeHeight
        }
    }

}