package com.calmperson.rule_registry.rule_view

import android.text.TextPaint
import com.calmperson.rule_registry.rule_view.cache.StringResCache
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode.Companion.NO_RES
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*

internal class NodeMeasurer(val textPaint: TextPaint, val stringCache: StringResCache) {

    fun measureNodes(ruleTree: RuleTree, buttonNodeWidth: Float, spaceNodeWidth: Float, nodeHeight: Float, nodePadding: Float) {
        val nodes = ruleTree.nodes
        val size = nodes.size

        var i = 0
        while (i < size) {
            val node = nodes[i++]

            node.width = when (node.type) {
                is TextNode -> {
                    if (node.textResId == NO_RES) throw IllegalStateException()
                    val text = stringCache.getString(
                        node.index,
                        node.textResId,
                        node.textArgs
                    )

                    val textWidth = textPaint.measureText(text)
                    node.textWidth = textWidth
                    textWidth
                }
                is IconButtonNode -> buttonNodeWidth
                is Space -> spaceNodeWidth
                is EndBranchNode -> 0f
            }

            node.height = nodeHeight

            node.padding = nodePadding
        }
    }

}