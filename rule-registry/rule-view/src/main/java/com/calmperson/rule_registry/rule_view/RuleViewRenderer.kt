package com.calmperson.rule_registry.rule_view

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
    private val stringResManager: StringResManager,
    private val drawableResManager: DrawableResManager,
    private val colorManager: ColorManager,
    private val colorMask: RuleTreeColorMask,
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
        defaultNodeWidth: Float,
    ) {
        val fm = textPaint.getFontMetrics()
        val nodeHeight = fm.descent - fm.ascent
        ruleTree.nodes.iterator().measureTree(defaultNodeWidth, nodeHeight, nodePadding)
        ruleTree.nodes.iterator().layoutTree(0f, verticalGap)
        ruleTree.nodes.iterator().postLayoutPass(ruleTree.lookup)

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

        val onBackgroundColor = colorManager.getOnBackgroundColor(node.type)

        val bounds = node.bounds
        when (node.type) {

            is RuleTreeNodeType.TextNode -> node.textResId?.let { id ->
                textPaint.color = onBackgroundColor
                textPaint.alpha = node.getAlphaAsInt()

                val text = stringResManager.getString(id, node.textArgs)

                val fm = textPaint.fontMetrics
                val x = node.centerX - textPaint.measureText(text) / 2f
                val y = node.centerY - (fm.ascent + fm.descent) / 2f

                canvas.withClip(bounds.left, bounds.top, bounds.right, bounds.bottom) {
                    canvas.drawText(text, x, y, textPaint)
                }
            }

            is RuleTreeNodeType.IconNode -> node.drawableResId?.let { id ->
                val drawable = drawableResManager.get(id)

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

    private fun Iterator<RuleTreeNode?>.measureTree(defaultNodeWidth: Float, nodeHeight: Float, nodePadding: Float) {
        if (!hasNext()) return
        val node = next() ?: return

        node.padding = nodePadding

        node.width = node.textResId?.let { id ->
            val text = stringResManager.getString(id, node.textArgs)
            textPaint.measureText(text)
        } ?: defaultNodeWidth

        node.height = nodeHeight

        if (node is RuleTreeConditionNode) {
            measureTree(defaultNodeWidth, nodeHeight, nodePadding)
            measureTree(defaultNodeWidth, nodeHeight, nodePadding)
            return
        }

        measureTree(defaultNodeWidth, nodeHeight, nodePadding)
    }

    private fun Iterator<RuleTreeNode?>.postLayoutPass(lookup: Map<InstanceId, RuleTreeNode>) {
        if (!hasNext()) return
        val node = next() ?: return

        node.computePoints(lookup)
        node.computeBounds()

        if (node is RuleTreeConditionNode) {
            postLayoutPass(lookup)
            postLayoutPass(lookup)
            return
        }

        postLayoutPass(lookup)
    }

}