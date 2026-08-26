package com.calmperson.rule_registry.rule_view

import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.text.TextPaint
import androidx.core.graphics.withClip
import androidx.core.graphics.withMatrix
import com.calmperson.rule_registry.rule_view.cache.DrawableResCache
import com.calmperson.rule_registry.rule_view.cache.StringResCache
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.RuleTreeColorMask
import com.calmperson.rule_registry.rule_view.tree.RuleTreeLayout.layoutTree
import com.calmperson.rule_registry.rule_view.tree.RuleTreeLayout.traceTree
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode.Companion.NO_RES
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType
import it.unimi.dsi.fastutil.floats.FloatArrayList

internal class Renderer(
    private val colorMask: RuleTreeColorMask,
    private val colorManager: ColorManager,
    private val stringCache: StringResCache,
    private val drawableCache: DrawableResCache,
    private val projMat: Matrix,
    private val treePaint: Paint,
    private val textPaint: TextPaint,
) {

    private val fontMetrics = Paint.FontMetrics()
    private val treePath = Path()
    private val rectF = RectF()
    private val points = FloatArrayList()

    fun draw(
        canvas: Canvas,
        ruleTree: RuleTree,
        verticalGap: Float
    ) {
        textPaint.getFontMetrics(fontMetrics)

        ruleTree.iterator.rewind()
        ruleTree.iterator.layoutTree(0f, verticalGap)

        points.clear()
        ruleTree.iterator.rewind()
        ruleTree.iterator.traceTree(points)

        val size = points.size
        treePath.rewind()
        if (size == 0 || size % 2 != 0) throw IllegalStateException()

        treePath.moveTo(points.getFloat(0), points.getFloat(1))
        var i = 2
        while (i < size - 1) {
            treePath.lineTo(points.getFloat(i), points.getFloat(i + 1))
            i += 2
        }
        treePath.close()


        colorMask.buildMask(ruleTree, projMat)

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

            if (node.targetHeight == 0f || node.targetWidth == 0f) continue

            val onBackgroundColor = colorManager.getOnBackgroundColor(node.type)

            val bounds = node.bounds()
            rectF.set(
                bounds.left - 0.5f, bounds.top - 0.5f,
                bounds.right + 0.5f, bounds.bottom + 0.5f
            )

            when (node.type) {

                is RuleTreeNodeType.TextNode -> {
                    if (node.textResId == NO_RES) continue

                    textPaint.color = onBackgroundColor
                    textPaint.alpha = node.getAlphaAsInt()

                    val text = stringCache.getString(
                        node.index,
                        node.textResId,
                        node.textArgs
                    )

                    val x = node.centerX - node.textWidth / 2f
                    val y = node.centerY - (fontMetrics.ascent + fontMetrics.descent) / 2f

                    canvas.withClip(rectF) {
                        canvas.drawText(text, x, y, textPaint)
                    }
                }

                is RuleTreeNodeType.IconNode -> {
                    if (node.drawableResId == NO_RES) continue

                    val drawable = drawableCache.get(
                        node.index,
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