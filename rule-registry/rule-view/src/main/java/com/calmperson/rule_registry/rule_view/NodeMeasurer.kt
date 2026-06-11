package com.calmperson.rule_registry.rule_view

import android.text.TextPaint
import com.calmperson.rule_registry.rule_view.cache.StringResCache
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode.Companion.NO_RES
import kotlin.math.max

internal class NodeMeasurer(val textPaint: TextPaint, val stringCache: StringResCache) {

    fun measureNodes(ruleTree: RuleTree, defaultNodeWidth: Float, nodeHeight: Float, nodePadding: Float) {
        val nodes = ruleTree.nodes
        val size = nodes.size

        var i = 0
        while (i < size) {
            val node = nodes[i++]

            node.textWidth = 0f
            if (node.textResId != NO_RES) {
                val text = stringCache.getString(
                    node.instanceId,
                    node.textResId,
                    node.textArgs
                )
                node.textWidth = textPaint.measureText(text)
            }

            node.width = max(defaultNodeWidth, node.textWidth)
            node.height = nodeHeight

            node.padding = nodePadding
        }
    }

}