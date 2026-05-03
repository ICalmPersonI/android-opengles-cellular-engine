package com.calmperson.rule_builder_fragment

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.BlendMode
import android.graphics.BlendModeColorFilter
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
import android.graphics.Typeface
import android.util.AttributeSet
import android.util.TypedValue
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import androidx.core.animation.addListener
import androidx.core.content.res.ResourcesCompat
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
import com.calmperson.rule_builder_fragment.RuleTreeUtils.isPointInPolygon
import java.util.UUID

class RuleTreeView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var rippleColor: Int = Color.DKGRAY
    private var treeBaseColor: Int = Color.WHITE
    private var backgroundColor: Int = Color.WHITE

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

    private val iconNodePath = Path()
    private var iconNodePaint = Paint().apply {
        isAntiAlias = true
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

    /*
    private var root: RuleTreeNode? = RuleBuilder.countNeighbors().plusSelf().isIn(
        array = byteArrayOf(0, 1, 2, 3, 5),
        thenBranch = RuleBuilder.withSelf().shl(1).or(0),
        elseBranch = RuleBuilder.countNeighbors().plusSelf().isIn(
            array = byteArrayOf(4, 6, 7, 8, 9),
            thenBranch = RuleBuilder.withSelf().shl(1).or(1),
            elseBranch = RuleBuilder.returns(1)
        )
    ).build(name = "Vote").parse(context)

     */

    init {
        setBackgroundColor(backgroundColor)
    }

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
        drawColor(treeBaseColor)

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

            drawNodeContent(root, this)
        }
    }

    private fun buildColorBitmask(node: RuleTreeNode?, canvas: Canvas) {
        if (node == null) return

        if (node is RuleTreeNodeGroup) {
            buildColorBitmask(node.subTree, canvas)
            return
        }

        if (!node.isVisible) {
            buildColorBitmask(node.next, canvas)
            return
        }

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

        nodeRectFPaint.colorFilter = PorterDuffColorFilter(node.color, PorterDuff.Mode.SRC)


        fun drawRipple() {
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

        when (node) {
            is RuleTreeIconNode -> {
                val r = nodeMetrics.height / 2f
                val radii = floatArrayOf(
                    0f, 0f,
                    0f, 0f,
                    0f, 0f,
                    0f, 0f
                )

                iconNodePaint.color = node.color
                iconNodePath.reset()
                when (node) {
                    is AddRight -> {
                        radii[2] = r; radii[3] = r; radii[4] = r; radii[5] = r
                        iconNodePath.addRoundRect(nodeRectF, radii, Path.Direction.CW)
                    }

                    is AddLeft -> {
                        iconNodePath.reset()
                        radii[0] = r; radii[1] = r; radii[6] = r; radii[7] = r
                        iconNodePath.addRoundRect(nodeRectF, radii, Path.Direction.CW)
                    }

                    else -> {
                        iconNodePath.addRect(nodeRectF, Path.Direction.CW)
                    }

                }
                iconNodePath.close()
                canvas.drawPath(iconNodePath, iconNodePaint)

                if (node.rippleProgress != 0f) {
                    canvas.withClip(iconNodePath) {
                        drawRipple()
                    }
                }

            }

            else -> {
                canvas.drawRect(nodeRectF, nodeRectFPaint)

                if (node.rippleProgress != 0f) {
                    canvas.withClip(nodeRectF) {
                        drawRipple()
                    }
                }
            }
        }

        if (node is RuleTreeCondition.Body.Condition) {
            buildColorBitmask(node.thenBranch, canvas)
            buildColorBitmask(node.elseBranch, canvas)
            return
        }

        buildColorBitmask(node.next, canvas)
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

        node.width = nodeMetrics.paddingStart + nodeMetrics.paddingEnd + when(node) {
            is RuleTreeTextNode -> textPaint.measureText(node.text)
            else -> nodeMetrics.width
        }
        node.height = nodeMetrics.paddingTop + nodeMetrics.paddingBottom + nodeMetrics.height

        if (node.scaleX != 0f) {
            node.width *= node.scaleX
        }
        if (node.scaleY != 0f) {
            node.height *= node.scaleY
        }

        node.centerX = node.x + node.width / 2f
        node.centerY = node.y + node.height / 2f

        node.depth = row


        if (node is RuleTreeCondition.Body.Condition) {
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

        if (node is RuleTreeCondition.Body.Condition) {
            buildTreePath(node.thenBranch, path)

            buildTreePath(node.elseBranch, path)
            val scaleFactor = node.getDistanceScaling(to = node.elseBranch)
            path.lineTo(node.x + node.width * (scaleFactor), node.elseBranch.y + node.elseBranch.height)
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

        val isDark = ColorUtils.calculateLuminance(node.color) < 0.5
        val color = if (!isDark || node.color == Color.TRANSPARENT) Color.BLACK else Color.WHITE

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
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    d.colorFilter = BlendModeColorFilter(color, BlendMode.SRC_IN)
                } else {
                    d.setColorFilter(color, PorterDuff.Mode.SRC_IN)
                }

                d.draw(canvas)
            }

            else -> { }
        }

        if (node is RuleTreeCondition.Body.Condition) {
            drawNodeContent(node.thenBranch, canvas)
            drawNodeContent(node.elseBranch, canvas)
            return
        }

        drawNodeContent(node.next, canvas)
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

    private var selectedNode: RuleTreeNode? = null

    private var pressedNode: RuleTreeNode? = null
    private var pressedPoint: PointF? = null
    private var rippleAnimator: ValueAnimator? = null

    private var expandAnimator: ValueAnimator? = null
    private var collapseAnimator: ValueAnimator? = null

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

                    selectedNode?.id?.let { id ->
                        val list = mutableListOf<RuleTreeNode>()
                        findById(root, id, list)
                        startCollapseAnimation(list.filter { node -> node is Space || node is RuleTreeIconNode })
                    }
                    selectedNode = currentNode
                    val list = mutableListOf<RuleTreeNode>()
                    findById(root, currentNode.id, list)
                    startExpandAnimation(list.filter { node -> node is Space || node is RuleTreeIconNode })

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

            if (node is RuleTreeCondition.Body.Condition) {
                helper(node.thenBranch)
                helper(node.elseBranch)
                return
            }

            helper(node.next)
        }

        helper(root)

        invalidate()
    }

    private fun startExpandAnimation(nodes: List<RuleTreeNode>) {
        expandAnimator?.cancel()

        expandAnimator = ValueAnimator.ofFloat(0.1f, 1f).apply {
            duration = 1000
            addUpdateListener {
                for (node in nodes) {
                    node.scaleX = it.animatedValue as Float
                    node.isVisible = true
                }
                invalidate()
            }

            start()
        }
    }

    private fun startCollapseAnimation(nodes: List<RuleTreeNode>) {
        collapseAnimator?.cancel()

        collapseAnimator = ValueAnimator.ofFloat(1f, 0f).apply {
            duration = 1000
            addUpdateListener {
                for (node in nodes) {
                    node.scaleX = it.animatedValue as Float
                }
                invalidate()
            }

            addListener(onEnd = {
                for (node in nodes) {
                    node.isVisible = false
                }
            })

            start()
        }
    }

    private fun findNodeAt(node: RuleTreeNode?, x: Float, y: Float): RuleTreeNode? {
        if (node == null) return null

        if (node is RuleTreeNodeGroup) {
            return findNodeAt(node.subTree, x, y)
        }

        if (node.width != 0f && isPointInPolygon(x, y, node.bounds)) return node

        if (node is RuleTreeCondition.Body.Condition) {
            val then = findNodeAt(node.thenBranch, x, y)
            if (then != null) return then
            val `else` = findNodeAt(node.elseBranch, x, y)
            if (`else` != null) return `else`
        }

        return findNodeAt(node.next, x, y)
    }

    private fun findById(node: RuleTreeNode?, uuid: UUID, list: MutableList<RuleTreeNode>) {
        if (node == null) return
        if (node is RuleTreeNodeGroup) {
            findById(node.subTree, uuid, list)
            return
        }

        if (node.id == uuid) list.add(node)


        if (node is RuleTreeCondition.Body.Condition) {
            findById(node.thenBranch, uuid, list)
            findById(node.elseBranch, uuid, list)
        }

        findById(node.next, uuid, list)
    }


}