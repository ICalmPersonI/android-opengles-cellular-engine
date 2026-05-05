package com.calmperson.rule_builder_fragment.rule_tree_view

import android.content.Context
import android.graphics.BlendMode
import android.graphics.BlendModeColorFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.RectF
import android.os.Build
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.withMatrix

class RuleTreeRenderer(
    private val context: Context,
    private val colorMask: RuleTreeColorMask,
    private val projMat: Matrix,
    private val treeLayoutManager: RuleTreeLayoutManager,
    private val treeMetrics: RuleTreeMetrics,
    private val treePaint: Paint,
    private val textPaint: Paint,
) {

    private val treePath = Path()
    private val points = mutableListOf<Float>()

    fun draw(canvas: Canvas, root: RuleTreeNode) {
        treeLayoutManager.layoutTree(root, treeMetrics.verticalGap, treeMetrics.nodeMetrics)

        treePath.rewind()
        points.clear()
        treeLayoutManager.traceTree(root, points)
        val size = points.size
        treePath.moveTo(points[0], points[1])
        for (i in 2 until size - 1 step 2) {
            treePath.lineTo(points[i], points[i + 1])
        }
        treePath.close()

        colorMask.buildMask(root, projMat)
        treePaint.setShader(colorMask.shader)

        canvas.withMatrix(projMat) {
            drawPath(treePath, treePaint)
            drawNodeContent(root, this)
        }
    }

    fun computeTreeBounds(rectF: RectF) {
        treePath.computeBounds(rectF, true)
    }

    private fun drawNodeContent(node: RuleTreeNode?, canvas: Canvas) {
        if (node == null) return

        if (node is RuleTreeNodeGroup) {
            drawNodeContent(node.subTree, canvas)
            return
        }

        if (!node.isVisible) {
            drawNodeContent(node.next, canvas)
            return
        }

        val isDark = ColorUtils.calculateLuminance(node.backgroundColor) < 0.5
        val color = if (!isDark || node.backgroundColor == Color.TRANSPARENT) Color.BLACK else Color.WHITE

        when (node) {

            is RuleTreeTextNode -> {
                textPaint.color = color

                val fm = textPaint.fontMetrics
                val x = node.centerX - textPaint.measureText(node.text) / 2f
                val y = node.centerY - (fm.ascent + fm.descent) / 2f

                canvas.drawText(node.text, x, y, textPaint)
            }

            is RuleTreeIconNode -> node.drawableResId?.let { id ->
                val d = ResourcesCompat.getDrawable(context.resources, id, null)!!
                d.setBounds(
                    (node.x + treeMetrics.nodeMetrics.paddingStart).toInt(),
                    (node.y + treeMetrics.nodeMetrics.paddingTop).toInt(),
                    (node.x + node.width - treeMetrics.nodeMetrics.paddingEnd).toInt(),
                    (node.y + node.height - treeMetrics.nodeMetrics.paddingBottom).toInt()
                )

                d.mutate()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    d.colorFilter = BlendModeColorFilter(color, BlendMode.SRC_IN)
                } else {
                    d.setColorFilter(color, PorterDuff.Mode.SRC_IN)
                }

                d.draw(canvas)
            }

            else -> {}
        }

        if (node is RuleTreeConditionNodeGroup.Body.Condition) {
            drawNodeContent(node.thenBranch, canvas)
            drawNodeContent(node.elseBranch, canvas)
            return
        }

        drawNodeContent(node.next, canvas)
    }

}