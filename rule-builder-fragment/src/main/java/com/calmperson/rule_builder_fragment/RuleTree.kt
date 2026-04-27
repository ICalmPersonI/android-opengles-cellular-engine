package com.calmperson.rule_builder_fragment

import DebugTree
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.CornerPathEffect
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.withMatrix
import kotlin.math.exp
import androidx.core.graphics.createBitmap

sealed class RuleTreeNode(
    val text: String,
    var x: Float = 0f,
    var y: Float = 0f,
    var width: Float = 0f,
    var height: Float = 0f,
    val color: Int,
    var depth: Int
) {

}

class RuleTreeConditionNode(
    text: String,
    val thenBranch: ThanRoot,
    var elseBranches: Array<ElseRoot>,
    color: Int = Color.BLACK,
) : RuleTreeNode(
    text = text,
    color = color,
    depth = 0
) {
}

class If(
    val next: RuleTreeNode? = null
) : RuleTreeNode(
    text = "if",
    color = Color.BLACK,
    depth = 0
)

class ThanRoot(
    val next: RuleTreeNode? = null
) : RuleTreeNode(
    text = "than",
    color = Color.BLACK,
    depth = 0
)

class ElseRoot(
    val next: RuleTreeNode? = null
) : RuleTreeNode(
    text = "else",
    color = Color.BLACK,
    depth = 0
)

class SimpleNode(
    text: String, val next: RuleTreeNode? = null,
    color: Int = Color.BLACK,
) : RuleTreeNode(
    text = text,
    color = color,
    depth = 0
)

class RuleTree @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    companion object {
        private const val VERTICAL_GAP = 64f
        private const val NODE_PADDING = 14f
    }

    private val path = Path()
    private val drawMatrix = Matrix()
    private val rectF = RectF()

    private val cornerPathEffect = CornerPathEffect(8f)
    private val pathPaint = Paint().apply {
        isAntiAlias = true
        pathEffect = cornerPathEffect
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val rectPaint = Paint().apply {
    }

    private val textPaint = Paint().apply {
        isAntiAlias = true
    }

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

    private val bounds = RectF()

    private var root: RuleTreeNode? = DebugTree.root

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)

        val desiredWidth = 400
        val finalWidth = when (widthMode) {
            MeasureSpec.EXACTLY -> widthSize
            MeasureSpec.AT_MOST -> minOf(desiredWidth, widthSize)
            MeasureSpec.UNSPECIFIED -> desiredWidth
            else -> desiredWidth
        }


        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

        val desiredHeight = 400
        val finalHeight = when (heightMode) {
            MeasureSpec.EXACTLY -> heightSize
            MeasureSpec.AT_MOST -> minOf(desiredHeight, heightSize)
            MeasureSpec.UNSPECIFIED -> desiredHeight
            else -> desiredHeight
        }

        setMeasuredDimension(finalWidth, finalHeight)
    }

    private var colorMask: Bitmap? = null
    private var colorMaskCanvas: Canvas? = null
    private var colorMaskShader: BitmapShader? = null

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        if (w > 0 && h > 0) {
            colorMask?.recycle()

            val bitmap = createBitmap(w, h)
            colorMask = bitmap
            colorMaskCanvas = Canvas(bitmap)

            colorMaskShader = BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        }
    }

    private val occupiedRows = hashSetOf<Int>()

    private val inverseMatrix = Matrix()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        occupiedRows.clear()
        firstWalk(root, 0f, 0f, 0)

        path.rewind()
        secondWalk(root, null, null, path)
        path.close()

        colorMaskCanvas?.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        colorMaskCanvas?.drawColor(Color.DKGRAY)

        colorMaskCanvas?.withMatrix(drawMatrix) {
            drawColors(root, this)
        }
        drawMatrix.invert(inverseMatrix)
        colorMaskShader?.setLocalMatrix(inverseMatrix)

        canvas.withMatrix(drawMatrix) {
            pathPaint.setShader(colorMaskShader)
            drawPath(path, pathPaint)

            drawText(root, canvas)
        }

    }

    private fun secondWalk(node: RuleTreeNode?, prev: RuleTreeNode?, isLastBranch: Boolean?, path: Path) {
        if (node == null) {
            return
        }

        when (node) {

            is If -> {
                path.lineTo(node.x, node.y)
                path.lineTo(node.x + node.width, node.y)
                secondWalk(node.next, node, null, path)
                path.lineTo(node.x, node.y + node.height)
            }

            is SimpleNode -> {
                path.lineTo(node.x, node.y)
                path.lineTo(node.x + node.width, node.y)
                secondWalk(node.next, node, null, path)
                if (node.next == null) {
                    path.lineTo(node.x + node.width, node.y + node.height)
                }
                path.lineTo(node.x, node.y + node.height)
            }

            is RuleTreeConditionNode -> {
                path.lineTo(node.x + node.width, node.y)
                secondWalk(node.thenBranch, node, null, path)
                val size = node.elseBranches.size
                for (i in 0 until size) {
                    val elseBranch = node.elseBranches[i]
                    secondWalk(elseBranch, node, i == size - 1, path)
                }
                path.lineTo(node.x, node.y + node.height)
            }

            is ThanRoot -> {
                path.lineTo(node.x + node.width, node.y)
                secondWalk(node.next, node, null, path)
                path.lineTo(node.x, node.y + node.height)
            }

            is ElseRoot -> {
                path.lineTo(node.x, node.y)
                path.lineTo(node.x + node.width, node.y)
                secondWalk(node.next, node, isLastBranch, path)
                if (isLastBranch ?: false) {
                    prev?.let { parent ->

                        val d = node.depth - parent.depth
                        val k = 0.1f
                        val scaleFactor = exp(-k * d)
                        path.lineTo(parent.x + parent.width * (scaleFactor), node.y + node.height)
                    }
                } else {
                    path.lineTo(node.x, node.y + node.height)
                }
            }

        }

    }

    private fun firstWalk(node: RuleTreeNode?, xOffset: Float, yOffset: Float, row: Int) {
        occupiedRows.add(row)

        if (node == null) return

        node.x = xOffset
        node.y = yOffset

        textPaint.textSize = 14f
        textPaint.typeface = Typeface.DEFAULT

        val width = textPaint.measureText(node.text) + NODE_PADDING * 2

        val fm = textPaint.getFontMetrics()
        val height = fm.descent - fm.ascent + NODE_PADDING * 2

        node.width = width
        node.height = height
        node.depth = row

        when (node) {
            is If -> {
                firstWalk(node.next, xOffset + width, yOffset, row)
            }

            is SimpleNode -> {
                firstWalk(node.next, xOffset + width, yOffset, row)
            }

            is RuleTreeConditionNode -> {
                firstWalk(node.thenBranch, xOffset + width, yOffset, row)

                for (elseBranch in node.elseBranches) {
                    var nextRow = row
                    while (occupiedRows.contains(nextRow)) {
                        nextRow++
                    }
                    firstWalk(elseBranch, xOffset + width, (VERTICAL_GAP + bounds.height()) * nextRow, nextRow)
                }

            }

            is ThanRoot -> {
                firstWalk(node.next, xOffset + width, yOffset, row)
            }

            is ElseRoot -> {
                firstWalk(node.next, xOffset + width, yOffset, row)
            }
        }

    }

    private fun drawText(node: RuleTreeNode?, canvas: Canvas) {
        if (node == null) {
            return
        }

        val isDark = ColorUtils.calculateLuminance(node.color) < 0.5
        val textColor = if (!isDark || node.color == Color.TRANSPARENT) Color.BLACK else Color.WHITE
        textPaint.color = textColor

        val centerX = node.x + node.width / 2f
        val centerY = node.y + node.height / 2f

        val textWidth = textPaint.measureText(node.text)

        val fm = textPaint.fontMetrics

        val x = centerX - textWidth / 2f
        val y = centerY - (fm.ascent + fm.descent) / 2f
        canvas.drawText(node.text, x, y, textPaint)

        when (node) {
            is If -> {
                drawText(node.next, canvas)
            }

            is SimpleNode -> {
                drawText(node.next, canvas)
            }

            is ElseRoot -> {
                drawText(node.next, canvas)
            }

            is ThanRoot -> {
                drawText(node.next, canvas)
            }

            is RuleTreeConditionNode -> {
                drawText(node.thenBranch, canvas)
                for (elseBranch in node.elseBranches) {
                    drawText(elseBranch, canvas)
                }
            }
        }
    }

    private fun drawColors(node: RuleTreeNode?, canvas: Canvas) {
        if (node == null) {
            return
        }

        if (node !is If && node !is RuleTreeConditionNode && node !is ThanRoot && node !is ElseRoot) {
            rectPaint.colorFilter = PorterDuffColorFilter(node.color, PorterDuff.Mode.SRC)

            rectF.set(node.x - 0.5f, node.y - 0.5f, node.x + node.width + 0.5f, node.y + node.height + 0.5f)
            canvas.drawRect(rectF, rectPaint)

        }

        when (node) {
            is If -> {
                drawColors(node.next, canvas)
            }

            is SimpleNode -> {
                drawColors(node.next, canvas)
            }

            is ElseRoot -> {
                drawColors(node.next, canvas)
            }

            is ThanRoot -> {
                drawColors(node.next, canvas)
            }

            is RuleTreeConditionNode -> {
                drawColors(node.thenBranch, canvas)
                for (elseBranch in node.elseBranches) {
                    drawColors(elseBranch, canvas)
                }
            }
        }
    }

}