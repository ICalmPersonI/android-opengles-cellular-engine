package com.calmperson.rule_builder_fragment.rule_tree_view.tree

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
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.withClip
import androidx.core.graphics.withMatrix
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Condition
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeIconNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeTextNode

class RuleTreeRenderer(
    private val context: Context,
    private val colorMask: RuleTreeColorMask,
    private val projMat: Matrix,
    private val treeLayoutManager: RuleTreeLayoutManager,
    private val treeMetrics: RuleTreeMetrics,
    private val treePaint: Paint,
    private val textPaint: TextPaint
) {

    private val treePath = Path()
    private val points = mutableListOf<Float>()

    fun draw(canvas: Canvas, ruleTree: RuleTree) {
        treeLayoutManager.layoutTree(ruleTree.tree, treeMetrics.verticalGap, treeMetrics.nodeMetrics)

        treePath.rewind()
        points.clear()
        treeLayoutManager.traceTree(ruleTree.tree, points, ruleTree.lookup)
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
            drawNodeContent(ruleTree.tree.iterator(), this)
        }
    }

    fun computeTreeBounds(rectF: RectF) {
        treePath.computeBounds(rectF, true)
    }

    private fun drawNodeContent(tree: Iterator<RuleTreeNode?>, canvas: Canvas) {
        if (!tree.hasNext()) return
        val node = tree.next() ?: return

        if (!node.isVisible) {
            drawNodeContent(tree, canvas)
            return
        }

        val isDark = ColorUtils.calculateLuminance(node.backgroundColor) < 0.5
        val color = if (!isDark || node.backgroundColor == Color.TRANSPARENT) Color.BLACK else Color.WHITE

        when (node) {

            is RuleTreeTextNode -> {
                textPaint.color = color
                textPaint.alpha = (node.alpha * 255).toInt()

                val fm = textPaint.fontMetrics
                val x = node.centerX - textPaint.measureText(node.text) / 2f
                val y = node.centerY - (fm.ascent + fm.descent) / 2f

                canvas.withClip(node.x, node.y, node.x + node.getWidth(), node.y + node.getHeight()) {
                    canvas.drawText(node.text, x, y, textPaint)
                }
            }

            is RuleTreeIconNode -> node.drawableResId?.let { id ->
                val d = ResourcesCompat.getDrawable(context.resources, id, null)!!
                d.setBounds(
                    (node.x + treeMetrics.nodeMetrics.paddingStart).toInt(),
                    (node.y + treeMetrics.nodeMetrics.paddingTop).toInt(),
                    (node.x + node.getWidth() - treeMetrics.nodeMetrics.paddingEnd).toInt(),
                    (node.y + node.getHeight() - treeMetrics.nodeMetrics.paddingBottom).toInt()
                )

                d.mutate()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    d.colorFilter = BlendModeColorFilter(color, BlendMode.SRC_IN)
                } else {
                    d.setColorFilter(color, PorterDuff.Mode.SRC_IN)
                }
                d.alpha = (node.alpha * 255).toInt()

                d.draw(canvas)
            }

            else -> {}
        }

        if (node is Condition) {
            drawNodeContent(tree, canvas)
            drawNodeContent(tree, canvas)
            return
        }

        drawNodeContent(tree, canvas)
    }

}