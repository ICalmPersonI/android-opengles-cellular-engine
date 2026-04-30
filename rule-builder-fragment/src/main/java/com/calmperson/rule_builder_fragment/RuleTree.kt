package com.calmperson.rule_builder_fragment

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
import android.graphics.PointF
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.graphics.Shader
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
import com.calmperson.rule.Rule
import com.calmperson.rule.RuleBuilder
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import com.calmperson.rule_builder_fragment.RuleTreeUtils.screenToWorld
import com.calmperson.rule_builder_fragment.RuleTreeUtils.getDistanceScaling
import com.calmperson.rule_builder_fragment.RuleTreeUtils.findNodeAt

class RuleTree @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var verticalGap = 24f

    private var rippleColor: Int = Color.DKGRAY
    private var backgroundColor: Int = Color.GRAY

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

    private var root: RuleTreeNode? = RuleBuilder.countNeighbors().plusSelf().isIn(
        array = byteArrayOf(0, 1, 2, 3, 5),
        thenBranch = RuleBuilder.withSelf().shl(1).or(0),
        elseBranch = RuleBuilder.countNeighbors().plusSelf().isIn(
            array = byteArrayOf(4, 6, 7, 8, 9),
            thenBranch = RuleBuilder.withSelf().shl(1).or(1),
            elseBranch = RuleBuilder.returns(1)
        )
    ).build(name = "Vote").parse(context)

    /*
    private var root: RuleTreeNode? = RuleBuilder.withSelf().and(1).isEquals(
        arg = 1,
        thenBranch = RuleBuilder.countNeighbors().isIn(
            array = byteArrayOf(2, 3),
            thenBranch = RuleBuilder.returns(1),
            elseBranch = RuleBuilder.returns(0)
        ),
        elseBranch = RuleBuilder.withSelf().and(1).isEquals(
            arg = 0,
            thenBranch = RuleBuilder.countNeighbors().isEquals(
                arg = 3,
                thenBranch = RuleBuilder.returns(1),
                elseBranch = RuleBuilder.returns(0)
            ),
            elseBranch = RuleBuilder.returns(0)
        )
    ).build(name = "GameOfLife").parse(context)

     */

    fun parse(rule: Rule) {
        this.root = rule.parse(context)
        invalidate()
    }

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
        drawColor(backgroundColor)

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

        if (node is RuleTreeActionNode) {
            nodeRectFPaint.colorFilter = PorterDuffColorFilter(node.color, PorterDuff.Mode.SRC)

            nodeRectF.set(
                node.x - 0.5f, node.y - 0.5f,
                node.x + node.width + 0.5f, node.y + node.height + 0.5f
            )
            canvas.drawRect(nodeRectF, nodeRectFPaint)

            canvas.withClip(nodeRectF) {
                nodeRectFPaint.colorFilter = null
                nodeRectFPaint.color = rippleColor

                val radius = max(nodeRectF.width(), nodeRectF.height()) * node.rippleProgress
                canvas.drawCircle(
                    pressedPoint?.x ?: nodeRectF.centerX(),
                    pressedPoint?.y ?: nodeRectF.centerY(),
                    radius,
                    nodeRectFPaint
                )
            }
        }


        if (node is RuleTreeConditionNode) {
            val bounds = node.bounds

            var left = Float.MAX_VALUE
            var top = Float.MAX_VALUE
            var right = Float.MIN_VALUE
            var bottom = Float.MIN_VALUE

            for (i in 0 until bounds.size - 1 step 2) {
                val x = bounds[i]
                val y = bounds[i + 1]
                left = min(left, x)
                top = min(top, y)
                right = max(right, x)
                bottom = max(bottom, y)
            }

            nodeRectF.set(left - 0.5f, top - 0.5f, right + 0.5f, bottom + 0.5f)

            canvas.withClip(nodeRectF) {
                nodeRectFPaint.colorFilter = null
                nodeRectFPaint.color = rippleColor

                val radius = max(nodeRectF.width(), nodeRectF.height()) * node.rippleProgress
                canvas.drawCircle(
                    pressedPoint?.x ?: nodeRectF.centerX(),
                    pressedPoint?.y ?: nodeRectF.centerY(),
                    radius,
                    nodeRectFPaint
                )
            }
        }


        when (node) {
            is RuleTreeConditionNode -> {
                buildColorBitmask(node.body.thenBranch, canvas)
                for (branch in node.body.elseBranches) {
                    buildColorBitmask(branch.next, canvas)
                }
            }

            else -> {
                buildColorBitmask(node.next, canvas)
            }
        }
    }

    private fun measureTree(
        node: RuleTreeNode?,
        xOffset: Float,
        yOffset: Float,
        row: Int,
        occupiedRows: HashSet<Int>
    ) {
        occupiedRows.add(row)

        if (node == null) return

        node.x = xOffset
        node.y = yOffset

        textPaint.textSize = node.textSize
        textPaint.typeface = node.typeface

        val fm = textPaint.getFontMetrics()
        val textWidth = textPaint.measureText(node.text)
        val textHeight = fm.descent - fm.ascent

        node.width = node.paddingStart + node.paddingEnd + textWidth
        node.height = node.paddingTop + node.paddingBottom + textHeight

        node.centerX = node.x + node.width / 2f
        node.centerY = node.y + node.height / 2f

        node.depth = row


        when (node) {
            is RuleTreeConditionNode.Body -> {
                measureTree(node.thenBranch, xOffset + node.width, yOffset, row, occupiedRows)

                for (branch in node.elseBranches) {
                    var nextRow = row
                    while (occupiedRows.contains(nextRow)) {
                        nextRow++
                    }

                    measureTree(
                        node = branch,
                        xOffset = xOffset + node.width,
                        yOffset = (verticalGap + node.height) * nextRow,
                        row = nextRow,
                        occupiedRows = occupiedRows
                    )
                }

            }

            else -> {
                measureTree(node.next, xOffset + node.width, yOffset, row, occupiedRows)
            }
        }

        node.computeBounds()
    }

    private fun RuleTreeNode.computeBounds() = if (this is RuleTreeConditionNode) {
        val elseBranchesCount = body.elseBranches.size

        bounds[0] = x
        bounds[1] = y

        bounds[2] = body.thenBranch.x + body.thenBranch.width
        bounds[3] = body.thenBranch.y

        bounds[4] = body.thenBranch.x + body.thenBranch.width
        bounds[5] = body.thenBranch.y + body.thenBranch.height

        bounds[6] = body.thenBranch.x
        bounds[7] = body.thenBranch.y + body.thenBranch.height

        for (i in 0 until elseBranchesCount) {
            val branch = body.elseBranches[i]
            val base = 8 + i * 8

            bounds[base] = branch.x
            bounds[base + 1] = branch.y

            bounds[base + 2] = branch.x + branch.width
            bounds[base + 3] = branch.y

            bounds[base + 4] = branch.x + branch.width
            bounds[base + 5] = branch.y + branch.height

            bounds[base + 6] = branch.x
            bounds[base + 7] = branch.y + branch.height
        }

        val lastBranch = body.elseBranches.last()
        val scaleFactor = body.getDistanceScaling(to = lastBranch)

        val base = 8 + elseBranchesCount * 8
        bounds[base] = body.x + body.width * (scaleFactor)
        bounds[base + 1] = lastBranch.y + lastBranch.height

        bounds[base + 2] = body.x
        bounds[base + 3] = body.y + height

        bounds[base + 4] = x
        bounds[base + 5] = y + height

        bounds[base + 6] = x
        bounds[base + 7] = y

    } else {

        bounds[0] = x
        bounds[1] = y

        bounds[2] = x + width
        bounds[3] = y

        bounds[4] = x + width
        bounds[5] = y + height

        bounds[6] = x
        bounds[7] = y + height
    }


    private fun buildTreePath(node: RuleTreeNode?, path: Path) {
        if (node == null) return

        path.lineTo(node.x, node.y)

        when (node) {

            is RuleTreeConditionNode.Body -> {
                buildTreePath(node.thenBranch, path)

                val size = node.elseBranches.size
                for (i in 0 until size) {
                    val branch = node.elseBranches[i]

                    buildTreePath(branch, path)
                }

                val lastBranch = node.elseBranches.last()
                val scaleFactor = node.getDistanceScaling(to = lastBranch)
                path.lineTo(node.x + node.width * (scaleFactor), lastBranch.y + lastBranch.height)
            }

            else -> {
                path.lineTo(node.x + node.width, node.y)
                buildTreePath(node.next, path)
            }

        }

        // Skip this part if the node is RuleTreeConditionNode.Body to avoid breaking the transition to the else branches.
        if (node !is RuleTreeConditionNode.Body) {
            path.lineTo(node.x + node.width, node.y + node.height)
            path.lineTo(node.x, node.y + node.height)
        }

    }

    private fun drawNodeLabels(node: RuleTreeNode?, canvas: Canvas) {
        if (node == null) return

        val isDark = ColorUtils.calculateLuminance(node.color) < 0.5
        textPaint.color =
            if (!isDark || node.color == Color.TRANSPARENT) Color.BLACK else Color.WHITE

        textPaint.textSize = node.textSize
        textPaint.typeface = node.typeface

        val fm = textPaint.fontMetrics
        val x = node.centerX - textPaint.measureText(node.text) / 2f
        val y = node.centerY - (fm.ascent + fm.descent) / 2f

        canvas.drawText(node.text, x, y, textPaint)

        when (node) {

            is RuleTreeConditionNode.Body -> {
                drawNodeLabels(node.thenBranch, canvas)
                for (branch in node.elseBranches) {
                    drawNodeLabels(branch, canvas)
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
    private var pressedPoint: PointF? = null
    private var rippleAnimator: ValueAnimator? = null

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        gestureDetector.onTouchEvent(event)

        pressedPoint = projMat.screenToWorld(event.x, event.y)
        val currentNode = pressedPoint?.let { point ->
            findNodeAt(root, point.x, point.y)
        }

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

        fun helper(node: RuleTreeNode?) {
            if (node == null) return

            node.rippleProgress = 0f

            if (node is RuleTreeConditionNode.Body) {
                helper(node.thenBranch)
                for (branch in node.elseBranches) {
                    helper(branch.next)
                }
            }

            helper(node.next)
        }

        helper(root)

        invalidate()
    }


}