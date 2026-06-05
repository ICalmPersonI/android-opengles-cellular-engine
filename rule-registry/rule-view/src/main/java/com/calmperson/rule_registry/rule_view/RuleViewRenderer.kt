package com.calmperson.rule_registry.rule_view

import android.content.Context
import android.graphics.BlendMode
import android.graphics.BlendModeColorFilter
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.RectF
import android.os.Build
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.withClip
import androidx.core.graphics.withMatrix
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.RuleTreeColorMask
import com.calmperson.rule_registry.rule_view.tree.RuleTreeLayout.layoutTree
import com.calmperson.rule_registry.rule_view.tree.RuleTreeLayout.traceTree
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeConditionNode
import com.calmperson.rule_registry.rule_view.tree.node.InstanceId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType

internal class RuleViewRenderer(
    private val colorMask: RuleTreeColorMask,
    private val context: Context,
    private val projMat: Matrix,
    private val treePaint: Paint,
    private val textPaint: TextPaint
) {

    private val treePath = Path()
    private val points = mutableListOf<Float>()

    fun draw(
        canvas: Canvas,
        ruleTree: RuleTree,
        verticalGap: Float,
        nodePadding: Float,
    ) {
        ruleTree.nodes.iterator().layoutTree(0f, verticalGap, nodePadding)
        ruleTree.lookup.values.forEach { node ->
            node.computePoints(ruleTree.lookup)
            node.computeBounds()
        }

        treePath.rewind()
        points.clear()
        ruleTree.nodes.iterator().traceTree(points, ruleTree.lookup)

        val size = points.size
        if (size < 2) return

        treePath.moveTo(points[0], points[1])
        for (i in 2 until size - 1 step 2) {
            treePath.lineTo(points[i], points[i + 1])
        }
        treePath.close()

        colorMask.buildMask(ruleTree, projMat)
        treePaint.setShader(colorMask.shader)

        canvas.withMatrix(projMat) {
            drawPath(treePath, treePaint)
            ruleTree.nodes.iterator().drawContent(this, ruleTree.lookup)
        }
    }

    fun computeTreeBounds(rectF: RectF) {
        treePath.computeBounds(rectF, true)
    }

    private fun Iterator<RuleTreeNode?>.drawContent(canvas: Canvas, nodes: Map<InstanceId, RuleTreeNode>) {
        if (!hasNext()) return
        val node = next() ?: return

        if (!node.isVisible) {
            drawContent(canvas, nodes)
            return
        }

        //val isDark = ColorUtils.calculateLuminance(node.params.backgroundColor) < 0.5
        //val color = if (!isDark || node.params.backgroundColor == Color.TRANSPARENT) Color.BLACK else Color.WHITE
        val onBackgroundColor = node.onBackgroundColor

        if (onBackgroundColor == null) {
            drawContent(canvas, nodes)
            return
        }

        val bounds = node.bounds
        when (node.type) {

            is RuleTreeNodeType.TextNode -> {
                textPaint.color = onBackgroundColor
                textPaint.alpha = node.getAlphaAsInt()

                val fm = textPaint.fontMetrics
                val x = node.centerX - textPaint.measureText(node.text) / 2f
                val y = node.centerY - (fm.ascent + fm.descent) / 2f

                canvas.withClip(bounds.left, bounds.top, bounds.right, bounds.bottom) {
                    node.text?.let { canvas.drawText(it, x, y, textPaint) }
                }
            }

            is RuleTreeNodeType.IconNode -> node.drawableResId?.let { id ->
                val drawable = ResourcesCompat.getDrawable(
                    context.resources, id, null
                ) ?: throw IllegalStateException()

                val padding = node.padding.toInt()
                drawable.setBounds(
                    bounds.left.toInt() + padding, bounds.top.toInt() + padding,
                    bounds.right.toInt() - padding, bounds.bottom.toInt() - padding
                )

                drawable.mutate()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    drawable.colorFilter = BlendModeColorFilter(onBackgroundColor, BlendMode.SRC_IN)
                } else {
                    drawable.setColorFilter(onBackgroundColor, PorterDuff.Mode.SRC_IN)
                }
                drawable.alpha = node.getAlphaAsInt()

                drawable.draw(canvas)
            }

            else -> {}
        }

        if (node is RuleTreeConditionNode) {
            drawContent(canvas, nodes)
            drawContent(canvas, nodes)
            return
        }

        drawContent( canvas, nodes)
    }

}