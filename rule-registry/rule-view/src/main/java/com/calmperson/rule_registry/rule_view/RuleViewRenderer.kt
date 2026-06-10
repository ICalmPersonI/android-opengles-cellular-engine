package com.calmperson.rule_registry.rule_view

import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.text.TextPaint
import androidx.core.graphics.withMatrix
import com.calmperson.rule_registry.rule_view.cache.DrawableResCache
import com.calmperson.rule_registry.rule_view.cache.StringResCache
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.RuleTreeColorMask
import com.calmperson.rule_registry.rule_view.tree.RuleTreeLayout
import com.calmperson.rule_registry.rule_view.tree.RuleTreeLayout.layoutTree
import com.calmperson.rule_registry.rule_view.tree.RuleTreeLayout.traceTree
import com.calmperson.rule_registry.rule_view.tree.node.InstanceId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode.Companion.NO_RES
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType

internal class RuleViewRenderer(
    private val colorMask: RuleTreeColorMask,
    private val colorManager: ColorManager,
    private val stringCache: StringResCache,
    private val drawableCache: DrawableResCache,
    private val projMat: Matrix,
    private val treePaint: Paint,
    private val textPaint: TextPaint,
) {

    companion object {
        private const val MAX_POINTS_PER_NODE = 8
    }

    private val fontMetrics = Paint.FontMetrics()
    private val treePath = Path()
    private val points = FloatArray(InstanceId.MAX_VALUE * MAX_POINTS_PER_NODE)

    private val cursor = RuleTreeLayout.Cursor(0)
    private val pointsArrayCursor = RuleTreeLayout.Cursor(0)

    fun draw(
        canvas: Canvas,
        ruleTree: RuleTree,
        verticalGap: Float
    ) {
        textPaint.getFontMetrics(fontMetrics)

        cursor.reset()
        ruleTree.tree.layoutTree(0f, verticalGap, cursor)

        treePath.rewind()
        cursor.reset()
        pointsArrayCursor.reset()
        ruleTree.tree.traceTree(points, cursor, pointsArrayCursor)

        val size = pointsArrayCursor.index

        if (size < 2) return

        treePath.moveTo(points[0], points[1])
        var i = 2
        while (i < size - 1) {
            treePath.lineTo(points[i], points[i + 1])
            i += 2
        }
        treePath.close()


        colorMask.buildMask(ruleTree, projMat)
        treePaint.setShader(colorMask.shader)

        canvas.withMatrix(projMat) {
            drawPath(treePath, treePaint)
            ruleTree.drawContent(this)
        }
    }

    fun computeTreeBounds(rectF: RectF) {
        treePath.computeBounds(rectF, true)
    }

    private fun RuleTree.drawContent(canvas: Canvas) {
        val size = nodes.size
        var i = 0

        while (i < size) {
            val node = nodes[i++]

            if (!node.isVisible) continue

            val onBackgroundColor = colorManager.getOnBackgroundColor(node.type)

            val bounds = node.bounds()

            when (node.type) {

                is RuleTreeNodeType.TextNode -> {
                    if (node.textResId == NO_RES) continue

                    textPaint.color = onBackgroundColor
                    textPaint.alpha = node.getAlphaAsInt()

                    val text = stringCache.getString(
                        node.instanceId,
                        node.textResId,
                        node.textArgs
                    )

                    val x = node.centerX - node.textWidth / 2f
                    val y = node.centerY - (fontMetrics.ascent + fontMetrics.descent) / 2f

                    canvas.drawText(text, x, y, textPaint)
                }

                is RuleTreeNodeType.IconNode -> {
                    if (node.drawableResId == NO_RES) continue

                    val drawable = drawableCache.get(
                        node.instanceId,
                        node.drawableResId
                    )

                    val padding = node.padding.toInt()
                    drawable.setBounds(
                        bounds.left.toInt() + padding, bounds.top.toInt() + padding,
                        bounds.right.toInt() - padding, bounds.bottom.toInt() - padding
                    )
                    drawable.setTint(onBackgroundColor)
                    drawable.alpha = node.getAlphaAsInt()

                    drawable.draw(canvas)
                }

                else -> { }
            }

        }

    }

}