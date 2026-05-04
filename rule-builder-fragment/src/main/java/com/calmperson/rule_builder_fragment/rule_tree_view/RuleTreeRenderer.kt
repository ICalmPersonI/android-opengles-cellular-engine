package com.calmperson.rule_builder_fragment.rule_tree_view

import android.content.Context
import android.graphics.BlendMode
import android.graphics.BlendModeColorFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.CornerPathEffect
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.withMatrix
import com.calmperson.rule_builder_fragment.rule_tree_view.RuleTreeUtils.getDistanceScaling

class RuleTreeRenderer(
    private val context: Context,
    private val colorMask: RuleTreeColorMask,
    private val projMat: Matrix
) {

    private val treePath = Path()
    private val cornerTreePathEffect = CornerPathEffect(8f)
    private val treePathPaint = Paint().apply {
        isAntiAlias = true
        pathEffect = cornerTreePathEffect
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    private val textPaint = Paint().apply {
        isAntiAlias = true
        textSize = 14f
        typeface = Typeface.DEFAULT
    }

    private var nodeMetrics = RuleTreeNodeMetrics(
        paddingStart = 12f,
        paddingTop = 12f,
        paddingEnd = 12f,
        paddingBottom = 12f,
        height = run {
            val fm = textPaint.getFontMetrics()
            fm.descent - fm.ascent
        },
        width = 14f
    )
    private var verticalGap = 24f

    private val occupiedRows = hashSetOf<Int>()

    fun computeTreeBounds(rectF: RectF) {
        treePath.computeBounds(rectF, true)
    }

    fun draw(canvas: Canvas, root: RuleTreeNode) {
        occupiedRows.clear()
        measureTree(root, 0f, 0f, 0, occupiedRows)

        treePath.rewind()
        buildTreePath(root, treePath)
        treePath.close()

        colorMask.buildMask(root, projMat)
        treePathPaint.setShader(colorMask.shader)

        canvas.withMatrix(projMat) {
            drawPath(treePath, treePathPaint)
            drawNodeContent(root, this)
        }
    }

    private fun measureTree(
        node: RuleTreeNode?,
        xOffset: Float,
        yOffset: Float,
        row: Int,
        occupiedRows: HashSet<Int>
    ) {
        if (node == null) return
        occupiedRows.add(row)

        if (node is RuleTreeNodeGroup) {
            measureTree(node.subTree, xOffset, yOffset, row, occupiedRows)
            return
        }

        if (!node.isVisible) {
            measureTree(node.next, xOffset, yOffset, row, occupiedRows)
            return
        }

        node.x = xOffset
        node.y = yOffset

        node.width = nodeMetrics.paddingStart + nodeMetrics.paddingEnd + when (node) {
            is RuleTreeTextNode -> textPaint.measureText(node.text)
            else -> nodeMetrics.width
        }
        node.height = nodeMetrics.paddingTop + nodeMetrics.paddingBottom + nodeMetrics.height

        node.width *= node.scaleX
        node.height *= node.scaleY

        node.centerX = node.x + node.width / 2f
        node.centerY = node.y + node.height / 2f

        node.depth = row


        if (node is RuleTreeConditionNodeGroup.Body.Condition) {
            measureTree(node.thenBranch, xOffset + node.width, yOffset, row, occupiedRows)

            var nextRow = row
            while (occupiedRows.contains(nextRow)) {
                nextRow++
            }
            measureTree(
                node = node.elseBranch,
                xOffset = xOffset + node.width,
                yOffset = (verticalGap + node.height) * nextRow,
                row = nextRow,
                occupiedRows = occupiedRows
            )
            return
        }

        measureTree(node.next, xOffset + node.width, yOffset, row, occupiedRows)

        node.measureBounds()
    }

    private fun buildTreePath(node: RuleTreeNode?, path: Path) {
        if (node == null) return

        if (node is RuleTreeNodeGroup) {
            buildTreePath(node.subTree, path)
            return
        }

        if (!node.isVisible) {
            buildTreePath(node.next, path)
            return
        }

        path.lineTo(node.x, node.y)

        if (node is RuleTreeConditionNodeGroup.Body.Condition) {
            buildTreePath(node.thenBranch, path)

            buildTreePath(node.elseBranch, path)
            val scaleFactor = node.getDistanceScaling(to = node.elseBranch)
            path.lineTo(
                node.x + node.width * (scaleFactor),
                node.elseBranch.y + node.elseBranch.height
            )
            return
        }

        path.lineTo(node.x + node.width, node.y)

        buildTreePath(node.next, path)

        path.lineTo(node.x + node.width, node.y + node.height)
        path.lineTo(node.x, node.y + node.height)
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
                    (node.x + nodeMetrics.paddingStart).toInt(),
                    (node.y + nodeMetrics.paddingTop).toInt(),
                    (node.x + node.width - nodeMetrics.paddingEnd).toInt(),
                    (node.y + node.height - nodeMetrics.paddingBottom).toInt()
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