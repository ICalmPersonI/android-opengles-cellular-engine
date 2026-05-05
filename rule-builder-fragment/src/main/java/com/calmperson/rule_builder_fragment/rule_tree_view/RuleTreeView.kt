package com.calmperson.rule_builder_fragment.rule_tree_view

import android.R
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.CornerPathEffect
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.util.TypedValue
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import com.calmperson.rule.Rule
import kotlin.math.roundToInt
import com.calmperson.rule_builder_fragment.rule_tree_view.RuleTreeUtils.screenToWorld
import com.calmperson.rule_builder_fragment.rule_tree_view.animation.RuleTreeNodeGroupExpandAnimationController
import com.calmperson.rule_builder_fragment.rule_tree_view.animation.RuleTreeNodePressAnimationController

class RuleTreeView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val treeNodeGroupExpandAnimationController = RuleTreeNodeGroupExpandAnimationController(this)
    private val treeNodePressAnimationController = RuleTreeNodePressAnimationController(this)

    private val treePaint = Paint().apply {
        isAntiAlias = true
        pathEffect = CornerPathEffect(8f)
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    private val textPaint = Paint().apply {
        isAntiAlias = true
        textSize = 14f
        typeface = Typeface.DEFAULT
    }

    private val treeMetrics = RuleTreeMetrics(
        nodeMetrics = RuleTreeMetrics.NodeMetrics(
            paddingStart = 12f,
            paddingTop = 12f,
            paddingEnd = 12f,
            paddingBottom = 12f,
            defaultHeight = run {
                val fm = textPaint.getFontMetrics()
                fm.descent - fm.ascent
            },
            defaultWidth = 14f
        ),
        verticalGap = 24f
    )

    private val treeBounds = RectF()

    private val treeProjMat = Matrix()

    private val treeColorMask = RuleTreeColorMask(rippleColor = Color.GRAY)

    private val treeLayoutManager = RuleTreeLayoutManager(
        object : RuleTreeLayoutManager.TextMeasurer {
            override fun measureWidth(text: String): Float = textPaint.measureText(text)
        }
    )
    private val treeRenderer = RuleTreeRenderer(
        context = context,
        colorMask = treeColorMask,
        projMat = treeProjMat,
        treeLayoutManager = treeLayoutManager,
        treeMetrics = treeMetrics,
        treePaint = treePaint,
        textPaint = textPaint
    )

    private var root: RuleTreeNode? = null

    fun update(rule: Rule?) {
        if (rule == null) {
            this.root == null
        } else {
            this.root = rule.parse(context)
        }
        invalidate()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()

        val typedValue = TypedValue()
        context.theme.resolveAttribute(R.attr.colorControlHighlight, typedValue, true)
        treeColorMask.rippleColor = typedValue.data
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()

        treeNodeGroupExpandAnimationController.cancelAll()
        treeNodePressAnimationController.cancelAll()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        treeRenderer.computeTreeBounds(treeBounds)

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

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        if (w > 0 && h > 0) {
            treeColorMask.resize(w, h)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        root?.let { treeRenderer.draw(canvas, it) }
    }

    private val gestureListener = object : GestureDetector.SimpleOnGestureListener() {
        override fun onScroll(
            e1: MotionEvent?,
            e2: MotionEvent,
            distanceX: Float,
            distanceY: Float
        ): Boolean {
            treeProjMat.postTranslate(-distanceX, -distanceY)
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
                treeProjMat.postScale(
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

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        gestureDetector.onTouchEvent(event)

        val world = treeProjMat.screenToWorld(event.x, event.y)
        if (world != null && root != null) {
            treeNodeGroupExpandAnimationController.handleEvent(event, world, root!!)
            treeNodePressAnimationController.handleEvent(event, world, root!!)
        }

        return true
    }

}