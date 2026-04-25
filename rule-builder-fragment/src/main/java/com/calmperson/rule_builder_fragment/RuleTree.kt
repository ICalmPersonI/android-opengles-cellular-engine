package com.calmperson.rule_builder_fragment

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.CornerPathEffect
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import androidx.core.graphics.withMatrix

sealed class RuleTreeNode(
    val text: String,
    var x: Float = 0f,
    var y: Float = 0f,
    val left: RuleTreeNode? = null,
    val right: RuleTreeNode? = null,
    val path: Path,
    val color: Int
) {

}

class RuleTreeConditionNode(
    text: String,
    val thenBranch: RuleTreeNode,
    val elseBranch: RuleTreeNode? = null,
    color: Int = Color.BLACK
) : RuleTreeNode(
    text = text,
    path = Path().apply {
        moveTo(0f, 3f)

        cubicTo(0f, 0f, 2f, 0f, 4f, 0f)
        lineTo(36f, 0f)

        cubicTo(38f, 0f, 40f, 0f, 40f, 3f)
        lineTo(40f, 8f)

        cubicTo(40f, 10f, 38f, 10f, 36f, 10f)
        lineTo(4f, 10f)

        cubicTo(2f, 10f, 0f, 10f, 0f, 10f)
        lineTo(0f, 8f)

        cubicTo(0f, 10f, 0f, 10f, 0f, 8f)
        lineTo(0f, 3f)

        close()
    },
    color = color,
    left = thenBranch,
    right = elseBranch
) {
}

class SimpleNode(
    text: String, val next: RuleTreeNode? = null,
    color: Int = Color.BLACK
) : RuleTreeNode(
    text = text,
    path = Path().apply {
        moveTo(0f, 3f)

        cubicTo(0f, 0f, 2f, 0f, 4f, 0f)
        lineTo(36f, 0f)

        cubicTo(38f, 0f, 40f, 0f, 40f, 3f)
        lineTo(40f, 8f)

        cubicTo(40f, 10f, 38f, 10f, 36f, 10f)
        lineTo(4f, 10f)

        cubicTo(2f, 10f, 0f, 10f, 0f, 10f)
        lineTo(0f, 8f)

        cubicTo(0f, 10f, 0f, 10f, 0f, 8f)
        lineTo(0f, 3f)

        close()
    },
    color = color,
    left = next
)

class RuleTree @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    private val cornerPathEffect = CornerPathEffect(5f)
    private val path = Path()

    private val drawMatrix = Matrix()

    private val gestureListener = object : GestureDetector.SimpleOnGestureListener() {
        override fun onScroll(
            e1: MotionEvent?,
            e2: MotionEvent,
            distanceX: Float,
            distanceY: Float
        ): Boolean {
            drawMatrix.postTranslate(-distanceX, -distanceY)
            invalidate()
            return true
        }

        override fun onDown(e: MotionEvent): Boolean = true
    }

    private val gestureDetector = GestureDetector(context, gestureListener)

    private val scaleDetector = ScaleGestureDetector(
        context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val scale = detector.scaleFactor
                drawMatrix.postScale(
                    scale,
                    scale,
                    detector.focusX,
                    detector.focusY
                )
                invalidate()
                return true
            }
        }
    )

    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        gestureDetector.onTouchEvent(event)
        return true
    }

    private val paint = Paint().apply {
        isAntiAlias = true
    }

    private val bounds = RectF()

    private var root: RuleTreeNode? = DebugTree.root

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)

        val desiredWidth = 400//itemWidth * COLUMNS
        val finalWidth = when (widthMode) {
            MeasureSpec.EXACTLY -> widthSize
            MeasureSpec.AT_MOST -> minOf(desiredWidth, widthSize)
            MeasureSpec.UNSPECIFIED -> desiredWidth
            else -> desiredWidth
        }


        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

        val desiredHeight = 400//itemHeight * ROWS
        val finalHeight = when (heightMode) {
            MeasureSpec.EXACTLY -> heightSize
            MeasureSpec.AT_MOST -> minOf(desiredHeight, heightSize)
            MeasureSpec.UNSPECIFIED -> desiredHeight
            else -> desiredHeight
        }

        setMeasuredDimension(finalWidth, finalHeight)
    }

    private val occupiedRows = hashSetOf<Int>()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        paint.color = Color.BLACK

        occupiedRows.clear()
        firstWalk(root, 0f, 0f, 0)

        path.rewind()
        secondWalk(root, null, path)
        path.close()

        paint.color = Color.BLACK
        paint.pathEffect = cornerPathEffect
        paint.strokeJoin = Paint.Join.ROUND
        paint.strokeCap = Paint.Cap.ROUND

        canvas.withMatrix(drawMatrix) {
            drawPath(path, paint)
        }
    }


    private fun secondWalk(node: RuleTreeNode?, than: Boolean?, path: Path) {
        if (node == null) {
            return
        }

        path.lineTo(node.x, node.y)
        path.lineTo(node.x + 40f, node.y)
        paint.color = node.color

        if (node.left == null && node.right == null) {
            path.lineTo(node.x + 40f, node.y + 10f)
        }

        when (node) {
            is SimpleNode -> {
                secondWalk(node.next, null, path)
            }

            is RuleTreeConditionNode -> {
                secondWalk(node.thenBranch, true, path)
                secondWalk(node.elseBranch, false, path)
            }
        }

        than?.let {
            if (it) {
                path.lineTo(node.x - 30f, node.y + 10f)
            } else {
                path.lineTo(node.x - 10f, node.y + 10f)
            }
        } ?: run {
            path.lineTo(node.x, node.y + 10f)
        }

    }

    private fun firstWalk(node: RuleTreeNode?, xOffset: Float, yOffset: Float, row: Int) {
        occupiedRows.add(row)

        if (node == null) return

        node.x = xOffset
        node.y = yOffset

        node.path.computeBounds(bounds, true)

        when (node) {
            is SimpleNode -> {
                firstWalk(node.next, xOffset + bounds.width(), yOffset, row)
            }

            else -> {
                if (node.left != null) {
                    var nextRow = row

                    firstWalk(
                        node.left,
                        xOffset + bounds.width(),
                        (20 + bounds.height()) * nextRow,
                        nextRow
                    )
                }

                if (node.right != null) {
                    var nextRow = row
                    while (occupiedRows.contains(nextRow)) {
                        nextRow++
                    }
                    firstWalk(node.right, xOffset + 10f, (20 + bounds.height()) * nextRow, nextRow)
                }
            }
        }

    }


    private fun Canvas.drawText(node: RuleTreeNode) {
        /*
        val isDark = ColorUtils.calculateLuminance(item.color) < 0.5
        val textColor = if (!isDark || item.color == Color.TRANSPARENT) Color.BLACK else Color.WHITE
        paint.color = textColor
        paint.typeface = font
        paint.textSize = fontSize


        val text = node.text
        this@RuleTree.simpleNode.computeBounds(bounds, true)
        val centerX = bounds.left + bounds.width() / 2f
        val centerY = bounds.top + bounds.height() / 2f

        val textWidth = paint.measureText(text)

        val fm = paint.fontMetrics

        val x = centerX - textWidth / 2f
        val y = centerY - (fm.ascent + fm.descent) / 2f

        drawText(text, x, y, paint)

         */
    }

}