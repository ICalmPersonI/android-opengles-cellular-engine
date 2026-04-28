package com.calmperson.rule_builder_fragment

import DebugTree
import android.animation.ValueAnimator
import android.annotation.SuppressLint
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
import android.util.TypedValue
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withClip
import androidx.core.graphics.withMatrix
import java.util.UUID
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.roundToInt

sealed class RuleTreeNode(
    val id: String = UUID.randomUUID().toString(),
    val next: RuleTreeNode? = null,
    val text: String,
    val textSize: Float = 14f,
    val typeface: Typeface = Typeface.DEFAULT,
    var x: Float = 0f,
    var y: Float = 0f,
    var centerX: Float = 0f,
    var centerY: Float = 0f,
    var paddingStart: Float = 14f,
    var paddingEnd: Float = 14f,
    var paddingTop: Float = 14f,
    var paddingBottom: Float = 14f,
    var width: Float = 0f,
    var height: Float = 0f,
    val color: Int,
    var depth: Int,
    var rippleProgress: Float = 0f,
    var bounds: FloatArray = floatArrayOf()
) {

    override fun equals(other: Any?): Boolean {
        if (other !is RuleTreeNode) return false
        return other.id == this.id
    }

    override fun hashCode(): Int {
        var result = textSize.hashCode()
        result = 31 * result + x.hashCode()
        result = 31 * result + y.hashCode()
        result = 31 * result + centerX.hashCode()
        result = 31 * result + centerY.hashCode()
        result = 31 * result + paddingStart.hashCode()
        result = 31 * result + paddingEnd.hashCode()
        result = 31 * result + paddingTop.hashCode()
        result = 31 * result + paddingBottom.hashCode()
        result = 31 * result + width.hashCode()
        result = 31 * result + height.hashCode()
        result = 31 * result + color
        result = 31 * result + depth
        result = 31 * result + rippleProgress.hashCode()
        result = 31 * result + id.hashCode()
        result = 31 * result + (next?.hashCode() ?: 0)
        result = 31 * result + text.hashCode()
        result = 31 * result + typeface.hashCode()
        return result
    }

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

    private var rippleColor: Int = Color.DKGRAY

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

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()

        val typedValue = TypedValue()
        context.theme.resolveAttribute(android.R.attr.colorControlHighlight, typedValue, true)
        rippleColor = typedValue.data
    }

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
        buildTreePath(root, treePath)
        treePath.close()
    }

    private fun Canvas.applyColorBitmask() {
        drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        drawColor(Color.CYAN)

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

            canvas.withClip(nodeRectF) {
                nodeRectFPaint.colorFilter = null
                nodeRectFPaint.color = rippleColor

                val radius = node.width * node.rippleProgress
                canvas.drawCircle(
                    node.centerX,
                    node.centerY,
                    radius,
                    nodeRectFPaint
                )
            }
        }


        if (node is RuleTreeConditionNode) {
            val bounds = node.bounds

            val left = bounds[0] - 0.5f
            val top = bounds[1] - 0.5f
            val right = bounds[bounds.size - 8] + 0.5f
            val bottom = bounds[bounds.size - 7] + 0.5f
            nodeRectF.set(left, top, right, bottom)


            canvas.withClip(nodeRectF) {
                nodeRectFPaint.colorFilter = null
                nodeRectFPaint.color = rippleColor

                val radius = max(nodeRectF.width(), nodeRectF.height()) * node.rippleProgress
                canvas.drawCircle(
                    nodeRectF.centerX(),
                    nodeRectF.centerY(),
                    radius,
                    nodeRectFPaint
                )
            }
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

        node.bounds = node.computeBounds()
    }

    private fun RuleTreeNode.computeBounds(): FloatArray {
        val node = this
        if (node is RuleTreeConditionNode) {
            val elseBranchesCount = node.elseBranches.size

            val bounds = FloatArray(8 + 8 * elseBranchesCount + 6)

            bounds[0] = node.x
            bounds[1] = node.y

            bounds[2] = node.thenBranch.x + node.thenBranch.width
            bounds[3] = node.thenBranch.y

            bounds[4] = node.thenBranch.x + node.thenBranch.width
            bounds[5] = node.thenBranch.y + node.thenBranch.height

            bounds[6] = node.thenBranch.x
            bounds[7] = node.thenBranch.y + node.thenBranch.height

            for (i in 0 until elseBranchesCount) {
                val elseBranch = node.elseBranches[i]
                val base = 8 + i * 8

                bounds[base]     = elseBranch.x
                bounds[base + 1] = elseBranch.y

                bounds[base + 2] = elseBranch.x + elseBranch.width
                bounds[base + 3] = elseBranch.y

                bounds[base + 4] = elseBranch.x + elseBranch.width
                bounds[base + 5] = elseBranch.y + elseBranch.height

                bounds[base + 6] = elseBranch.x
                bounds[base + 7] = elseBranch.y + elseBranch.height
            }

            val lastBranch = node.elseBranches.last()
            val scaleFactor = getDistanceScaling(node, lastBranch)

            val base = 8 + elseBranchesCount * 8
            bounds[base] = node.x + node.width * (scaleFactor)
            bounds[base + 1] = lastBranch.y + lastBranch.height

            bounds[base + 2] = node.x
            bounds[base + 3] = node.y + node.height

            bounds[base + 4] = node.x
            bounds[base + 5] = node.y

            return bounds
        }

        val bounds  = FloatArray(8)

        bounds[0] = node.x
        bounds[1] = node.y

        bounds[2] = node.x + node.width
        bounds[3] = node.y

        bounds[4] = node.x + node.width
        bounds[5] = node.y + node.height

        bounds[6] = node.x
        bounds[7] = node.y + node.height

        return bounds
    }

    private fun buildTreePath(node: RuleTreeNode?, path: Path) {
        if (node == null) return

        path.lineTo(node.x, node.y)

        when (node) {

            is RuleTreeConditionNode -> {
                buildTreePath(node.thenBranch, path)

                val size = node.elseBranches.size
                for (i in 0 until size) {
                    val elseBranch = node.elseBranches[i]

                    buildTreePath(elseBranch, path)
                }

                val lastBranch = node.elseBranches.last()
                val scaleFactor = getDistanceScaling(node, lastBranch)
                path.lineTo(node.x + node.width * (scaleFactor), lastBranch.y + lastBranch.height)
            }

            else -> {
                path.lineTo(node.x + node.width, node.y)

                buildTreePath(node.next, path)

                path.lineTo(node.x + node.width, node.y + node.height)
                path.lineTo(node.x, node.y + node.height)
            }

        }
    }

    private fun getDistanceScaling(parent: RuleTreeNode, node: RuleTreeNode): Float {
        val d = node.depth - parent.depth
        val k = 0.1f
        return exp(-k * d)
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

    private var pressedNode: RuleTreeNode? = null
    private var rippleAnimator: ValueAnimator? = null

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        gestureDetector.onTouchEvent(event)

        val pts = floatArrayOf(event.x, event.y)

        val inverse = Matrix()
        val currentNode = if (projMat.invert(inverse)) {
            inverse.mapPoints(pts)
            val worldX = pts[0]
            val worldY = pts[1]
            findNodeAt(root, worldX, worldY)
        } else null

        if (currentNode != pressedNode || currentNode == null) {
            resetRippleState()
            pressedNode = null
        }

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                pressedNode = currentNode
                if (currentNode != null) {
                    startRippleAnimation(currentNode)
                }
                return true
            }

            MotionEvent.ACTION_UP -> {
                if (currentNode != null && currentNode == pressedNode) {
                    //onItemClickListener
                    finishRippleAnimation(currentNode)
                }
                pressedNode = null
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                return true
            }

            else -> {
                resetRippleState()
                pressedNode = null
            }
        }

        return true
    }

    private fun startRippleAnimation(node: RuleTreeNode) {
        rippleAnimator?.cancel()

        rippleAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 150
            addUpdateListener {
                node.rippleProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    private fun finishRippleAnimation(node: RuleTreeNode) {
        rippleAnimator?.cancel()

        rippleAnimator = ValueAnimator.ofFloat(1f, 0f).apply {
            duration = 300
            addUpdateListener {
                node.rippleProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    private fun resetRippleState() {
        rippleAnimator?.apply {
            removeAllUpdateListeners()
            cancel()
        }
        rippleAnimator = null

        fun helder(node: RuleTreeNode?) {
            if (node == null) return

            node.rippleProgress = 0f

            if (node is RuleTreeConditionNode) {
                helder(node.thenBranch)
                for (branch in node.elseBranches) {
                    helder(branch.next)
                }
            }

            helder(node.next)
        }

        helder(root)

        invalidate()
    }

    private fun findNodeAt(node: RuleTreeNode?, x: Float, y: Float): RuleTreeNode? {
        if (node == null) return null

        if (isPointInPolygon(x, y, node.bounds)) return node

        if (node is RuleTreeConditionNode) {
            val then = findNodeAt(node.thenBranch, x, y)
            if (then != null) return then
            for (branch in node.elseBranches) {
                val `else` = findNodeAt(branch.next, x, y)
                if (`else`!= null) return `else`
            }
        }

        return findNodeAt(node.next, x, y)
    }

    /**
     * Determines if a point (x, y) is inside a polygon using the Ray Casting algorithm.
     *
     * It counts the number of times a horizontal ray starting from the point
     * intersects the polygon's edges. An odd number of intersections indicates
     * the point is inside the polygon (Jordan Curve Theorem).
     *
     * @param vertices Flat array of coordinates in [x0, y0, x1, y1, ...] format.
     * @return True if the point is contained within the polygon.
     */
    private fun isPointInPolygon(x: Float, y: Float, vertices: FloatArray): Boolean {
        var intersectCount = 0
        val count = vertices.size / 2
        for (i in 0 until count) {
            val x1 = vertices[i * 2]
            val y1 = vertices[i * 2 + 1]
            val x2 = vertices[((i + 1) % count) * 2]
            val y2 = vertices[((i + 1) % count) * 2 + 1]

            if ((y1 > y) != (y2 > y) && (x < (x2 - x1) * (y - y1) / (y2 - y1) + x1)) {
                intersectCount++
            }
        }
        return intersectCount % 2 != 0
    }

}