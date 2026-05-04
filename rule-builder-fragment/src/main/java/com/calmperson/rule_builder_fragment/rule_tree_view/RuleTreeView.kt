package com.calmperson.rule_builder_fragment.rule_tree_view

import android.R
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.RectF
import android.util.AttributeSet
import android.util.TypedValue
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import com.calmperson.rule.Rule
import com.calmperson.rule.RuleBuilder
import kotlin.math.roundToInt
import com.calmperson.rule_builder_fragment.rule_tree_view.RuleTreeUtils.screenToWorld

class RuleTreeView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var backgroundColor: Int = Color.WHITE

    private val treeNodeGroupExpandAnimationController = RuleTreeNodeGroupExpandAnimationController(this)
    private val treeNodePressAnimationController = RuleTreeNodePressAnimationController(this)

    private val treeBounds = RectF()
    private val treeProjMat = Matrix()
    private val treeColorMask = RuleTreeColorMask(rippleColor = Color.GRAY, defaultColor = Color.WHITE)
    private val treeRenderer = RuleTreeRenderer(context = context, colorMask = treeColorMask, projMat = treeProjMat)

    init {
        setBackgroundColor(Color.WHITE)
    }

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
            treeColorMask.onSizeChanged(w, h)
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


    override fun setBackgroundColor(color: Int) {
        this.backgroundColor = color
        treeColorMask.defaultColor = color
        super.setBackgroundColor(color)
    }


}