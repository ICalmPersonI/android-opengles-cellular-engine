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
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withMatrix
import kotlin.math.exp
import kotlin.math.roundToInt

sealed class RuleTreeNode(
    val text: String,
    val textSize: Float = 14f,
    val typeface: Typeface = Typeface.DEFAULT,
    var x: Float = 0f,
    var y: Float = 0f,
    var centerX: Float = 0f,
    var centerY: Float = 0f,
    var paddingStart: Float = 14f, var paddingEnd: Float = 14f,
    var paddingTop: Float = 14f, var paddingBottom: Float = 14f,
    var width: Float = 0f,
    var height: Float = 0f,
    val color: Int,
    var depth: Int,
    val next: RuleTreeNode? = null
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
    next: RuleTreeNode? = null
) : RuleTreeNode(
    text = "if",
    color = Color.BLACK,
    depth = 0,
    next = next
)

class ThanRoot(
    next: RuleTreeNode? = null
) : RuleTreeNode(
    text = "than",
    color = Color.BLACK,
    depth = 0,
    next = next
)

class ElseRoot(
    next: RuleTreeNode? = null
) : RuleTreeNode(
    text = "else",
    color = Color.BLACK,
    depth = 0,
    next = next
)

class SimpleNode(
    text: String, next: RuleTreeNode? = null,
    color: Int = Color.BLACK,
) : RuleTreeNode(
    text = text,
    color = color,
    depth = 0,
    next = next
)

class RuleTree @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    companion object {
        private const val VERTICAL_GAP = 24f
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
        measureTree(root, 0f, 0f, 0, occupiedRows)

        treePath.rewind()
        buildTreePath(root, null, null, treePath)
        treePath.close()
    }

    private fun Canvas.applyColorBitmask() {
        drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        drawColor(Color.DKGRAY)

        // Apply projection matrix to the Canvas.
        // screen = projMat * local
        withMatrix(projMat) {
            buildColorBitmask(root, this)
        }

        // IMPORTANT:
        // Canvas has already transformed geometry using projMat (local -> screen).
        // However, the Shader operates in screen space by default and has no knowledge
        // of this transformation.
        //
        // To correctly map the shader texture to the transformed geometry, we must
        // convert screen coordinates back to local coordinates:
        //
        // local = inverse(projMat) * screen
        //
        // Without this, the same transform would be applied twice (once by Canvas,
        // once by Shader), resulting in incorrect scaling/translation.
        projMat.invert(colorMaskProjMat)

        // Apply the inverse matrix to the shader.
        // This makes the shader sample texture in local space, keeping it aligned
        // with the transformed geometry.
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
        if (node == null) return

        if (node is SimpleNode) {
            nodeRectFPaint.colorFilter = PorterDuffColorFilter(node.color, PorterDuff.Mode.SRC)

            nodeRectF.set(
                node.x - 0.5f, node.y - 0.5f,
                node.x + node.width + 0.5f, node.y + node.height + 0.5f
            )
            canvas.drawRect(nodeRectF, nodeRectFPaint)
        }

        when (node) {
            is RuleTreeConditionNode -> {
                buildColorBitmask(node.thenBranch, canvas)
                for (elseBranch in node.elseBranches) {
                    buildColorBitmask(elseBranch, canvas)
                }
            }

            else -> {
                buildColorBitmask(node.next, canvas)
            }
        }
    }

    private fun measureTree(node: RuleTreeNode?, xOffset: Float, yOffset: Float, row: Int, occupiedRows: HashSet<Int>) {
        occupiedRows.add(row)

        if (node == null) return

        node.x = xOffset
        node.y = yOffset

        textPaint.textSize = node.textSize
        textPaint.typeface = node.typeface

        val fm = textPaint.getFontMetrics()
        val textWidth = textPaint.measureText(node.text)
        val textHeight = fm.descent - fm.ascent

        node.width  = node.paddingStart + node.paddingEnd    + textWidth
        node.height = node.paddingTop   + node.paddingBottom + textHeight

        node.centerX = node.x + node.width / 2f
        node.centerY = node.y + node.height / 2f

        node.depth = row


        when (node) {
            is RuleTreeConditionNode -> {
                measureTree(node.thenBranch, xOffset + node.width, yOffset, row, occupiedRows)

                for (elseBranch in node.elseBranches) {
                    var nextRow = row
                    while (occupiedRows.contains(nextRow)) {
                        nextRow++
                    }
                    measureTree(elseBranch, xOffset + node.width, (VERTICAL_GAP + node.height) * nextRow, nextRow, occupiedRows)
                }

            }

            else -> {
                measureTree(node.next, xOffset + node.width, yOffset, row, occupiedRows)
            }
        }

    }

    private fun buildTreePath(node: RuleTreeNode?, prev: RuleTreeNode?, isLastBranch: Boolean?, path: Path) {
        if (node == null) return

        path.lineTo(node.x, node.y)

        when (node) {

            is RuleTreeConditionNode -> {
                buildTreePath(node.thenBranch, node, null, path)

                val size = node.elseBranches.size
                for (i in 0 until size) {
                    val elseBranch = node.elseBranches[i]
                    buildTreePath(elseBranch, node, i == size - 1, path)
                }
            }

            else -> {
                path.lineTo(node.x + node.width, node.y)

                buildTreePath(node.next, node, isLastBranch, path)

                if (node.next == null) {
                    path.lineTo(node.x + node.width, node.y + node.height)
                }
            }

        }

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

    private fun drawNodeLabels(node: RuleTreeNode?, canvas: Canvas) {
        if (node == null) return

        val isDark = ColorUtils.calculateLuminance(node.color) < 0.5
        textPaint.color = if (!isDark || node.color == Color.TRANSPARENT) Color.BLACK else Color.WHITE

        textPaint.textSize = node.textSize
        textPaint.typeface = node.typeface

        val fm = textPaint.fontMetrics
        val x = node.centerX - textPaint.measureText(node.text) / 2f
        val y = node.centerY - (fm.ascent + fm.descent) / 2f

        canvas.drawText(node.text, x, y, textPaint)

        when (node) {

            is RuleTreeConditionNode -> {
                drawNodeLabels(node.thenBranch, canvas)
                for (elseBranch in node.elseBranches) {
                    drawNodeLabels(elseBranch, canvas)
                }
            }

            else -> {
                drawNodeLabels(node.next, canvas)
            }

        }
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

}