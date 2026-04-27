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
import kotlin.math.roundToInt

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
        private const val VERTICAL_GAP = 24f
        private const val NODE_PADDING = 14f
    }

    private val treeBounds = RectF()
    private val treePath = Path()
    private val projMat = Matrix()
    private val nodeRectF = RectF()

    private val cornerTreePathEffect = CornerPathEffect(8f)
    private val treePathPaint = Paint().apply {
        isAntiAlias = true
        pathEffect = cornerTreePathEffect
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val nodeRectFPaint = Paint().apply {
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
            projMat.postTranslate(-distanceX, -distanceY)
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
                projMat.postScale(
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

    private var root: RuleTreeNode? = DebugTree.root

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        treePath.computeBounds(treeBounds, true)

        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)

        val desiredWidth = treeBounds.width().roundToInt()
        val finalWidth = when (widthMode) {
            MeasureSpec.EXACTLY -> widthSize
            MeasureSpec.AT_MOST -> minOf(desiredWidth, widthSize)
            MeasureSpec.UNSPECIFIED -> desiredWidth
            else -> desiredWidth
        }


        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

        val desiredHeight = treeBounds.height().roundToInt()
        val finalHeight = when (heightMode) {
            MeasureSpec.EXACTLY -> heightSize
            MeasureSpec.AT_MOST -> minOf(desiredHeight, heightSize)
            MeasureSpec.UNSPECIFIED -> desiredHeight
            else -> desiredHeight
        }

        setMeasuredDimension(finalWidth, finalHeight)
    }

    private val colorMaskProjMat = Matrix()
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

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        prepareTree()
        colorMaskCanvas?.applyColorBitmask()
        canvas.drawTree()
    }

    private val occupiedRows = hashSetOf<Int>()

    private fun prepareTree() {
        occupiedRows.clear()
        measureTree(root, 0f, 0f, 0)

        treePath.rewind()
        buildTreePath(root, null, null, treePath)
        treePath.close()
    }

    private fun Canvas.applyColorBitmask() {
        drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        drawColor(Color.DKGRAY)

        withMatrix(projMat) {
            buildColorBitmask(root, this)
        }

        projMat.invert(colorMaskProjMat)
        colorMaskShader?.setLocalMatrix(colorMaskProjMat)
    }

    private fun Canvas.drawTree() {
        withMatrix(projMat) {
            treePathPaint.setShader(colorMaskShader)
            drawPath(treePath, treePathPaint)

            drawNodeLabels(root, this)
        }
    }

    private fun buildColorBitmask(node: RuleTreeNode?, canvas: Canvas) {
        if (node == null) {
            return
        }

        if (node !is If && node !is RuleTreeConditionNode && node !is ThanRoot && node !is ElseRoot) {
            nodeRectFPaint.colorFilter = PorterDuffColorFilter(node.color, PorterDuff.Mode.SRC)

            nodeRectF.set(node.x - 0.5f, node.y - 0.5f, node.x + node.width + 0.5f, node.y + node.height + 0.5f)
            canvas.drawRect(nodeRectF, nodeRectFPaint)

        }

        when (node) {
            is If -> {
                buildColorBitmask(node.next, canvas)
            }

            is SimpleNode -> {
                buildColorBitmask(node.next, canvas)
            }

            is ElseRoot -> {
                buildColorBitmask(node.next, canvas)
            }

            is ThanRoot -> {
                buildColorBitmask(node.next, canvas)
            }

            is RuleTreeConditionNode -> {
                buildColorBitmask(node.thenBranch, canvas)
                for (elseBranch in node.elseBranches) {
                    buildColorBitmask(elseBranch, canvas)
                }
            }
        }
    }

    private fun measureTree(node: RuleTreeNode?, xOffset: Float, yOffset: Float, row: Int) {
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
                measureTree(node.next, xOffset + width, yOffset, row)
            }

            is SimpleNode -> {
                measureTree(node.next, xOffset + width, yOffset, row)
            }

            is RuleTreeConditionNode -> {
                measureTree(node.thenBranch, xOffset + width, yOffset, row)

                for (elseBranch in node.elseBranches) {
                    var nextRow = row
                    while (occupiedRows.contains(nextRow)) {
                        nextRow++
                    }
                    measureTree(elseBranch, xOffset + width, (VERTICAL_GAP + height) * nextRow, nextRow)
                }

            }

            is ThanRoot -> {
                measureTree(node.next, xOffset + width, yOffset, row)
            }

            is ElseRoot -> {
                measureTree(node.next, xOffset + width, yOffset, row)
            }
        }

    }

    private fun buildTreePath(node: RuleTreeNode?, prev: RuleTreeNode?, isLastBranch: Boolean?, path: Path) {
        if (node == null) return

        when (node) {

            is If -> {
                path.lineTo(node.x, node.y)
                path.lineTo(node.x + node.width, node.y)
                buildTreePath(node.next, node, null, path)
                path.lineTo(node.x, node.y + node.height)
            }

            is SimpleNode -> {
                path.lineTo(node.x, node.y)
                path.lineTo(node.x + node.width, node.y)
                buildTreePath(node.next, node, null, path)
                if (node.next == null) {
                    path.lineTo(node.x + node.width, node.y + node.height)
                }
                path.lineTo(node.x, node.y + node.height)
            }

            is RuleTreeConditionNode -> {
                path.lineTo(node.x + node.width, node.y)
                buildTreePath(node.thenBranch, node, null, path)
                val size = node.elseBranches.size
                for (i in 0 until size) {
                    val elseBranch = node.elseBranches[i]
                    buildTreePath(elseBranch, node, i == size - 1, path)
                }
                path.lineTo(node.x, node.y + node.height)
            }

            is ThanRoot -> {
                path.lineTo(node.x + node.width, node.y)
                buildTreePath(node.next, node, null, path)
                path.lineTo(node.x, node.y + node.height)
            }

            is ElseRoot -> {
                path.lineTo(node.x, node.y)
                path.lineTo(node.x + node.width, node.y)
                buildTreePath(node.next, node, isLastBranch, path)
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

    private fun drawNodeLabels(node: RuleTreeNode?, canvas: Canvas) {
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
                drawNodeLabels(node.next, canvas)
            }

            is SimpleNode -> {
                drawNodeLabels(node.next, canvas)
            }

            is ElseRoot -> {
                drawNodeLabels(node.next, canvas)
            }

            is ThanRoot -> {
                drawNodeLabels(node.next, canvas)
            }

            is RuleTreeConditionNode -> {
                drawNodeLabels(node.thenBranch, canvas)
                for (elseBranch in node.elseBranches) {
                    drawNodeLabels(elseBranch, canvas)
                }
            }
        }
    }

}