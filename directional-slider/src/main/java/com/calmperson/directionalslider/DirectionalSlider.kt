package com.calmperson.directionalslider

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.core.content.withStyledAttributes
import androidx.core.graphics.ColorUtils
import com.calmperson.directionalslider.Helper.snapToStep
import com.calmperson.directionalslider.Utils.dpToPx
import com.calmperson.verticalslider.R
import com.google.android.material.color.MaterialColors

class DirectionalSlider : View {

    companion object {
        private const val DEFAULT_DIRECTION_ID = 1

        private const val DEFAULT_CORNER_RADIUS = 25f
        private const val DEFAULT_VALUE = 0f
        private const val DEFAULT_VALUE_FROM = 0f
        private const val DEFAULT_VALUE_TO = 10f
        private const val DEFAULT_STEP = 1f

        private const val TRACK_BASE_COLOR_ALPHA = 155
    }

    private var direction: Direction = Direction.get(DEFAULT_DIRECTION_ID)
    private var renderer: Renderer = changeDirection(direction)

    private var h: Float = 0f
    private var w: Float = 0f


    private val rectPaint = Paint().apply { isAntiAlias = true }
    private val base = RectF()
    private val trackBase = RectF()
    private val trackActive = RectF()
    private var trackActiveMinStep: Float = 0f
    private var cornerRadius: Float = DEFAULT_CORNER_RADIUS

    private var currentProgress: Float = Renderer.MIN_PROGRESS

    private val textPaint = Paint().apply { isAntiAlias = true }
    private var fontFamily: String? = null
    private var textFormatPattern: String? = null

    private var textColor: Int = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnPrimary)
    private var baseColor: Int = MaterialColors.getColor(this, com.google.android.material.R.attr.colorPrimary)
    private var trackBaseColor: Int = ColorUtils.setAlphaComponent(
        MaterialColors.getColor(this, com.google.android.material.R.attr.colorPrimary),
        TRACK_BASE_COLOR_ALPHA
    )
    private var thumbColor: Int = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnPrimary)

    private var valueFrom: Float = DEFAULT_VALUE_FROM
    private var valueTo: Float = DEFAULT_VALUE_TO
    private var step: Float = DEFAULT_STEP
    private var value: Float = DEFAULT_VALUE

    private var onValueChangeListener: (Float) -> Unit = { value -> }

    private var changeProgressAnimation: ValueAnimator? = null

    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet? = null) : super(context, attrs) {
        attrs?.let {
            context.withStyledAttributes(it, R.styleable.DirectionalSlider) {
                cornerRadius = getDimension(R.styleable.DirectionalSlider_cornerRadius, DEFAULT_CORNER_RADIUS)
                value = getFloat(R.styleable.DirectionalSlider_value, DEFAULT_VALUE)
                valueFrom = getFloat(R.styleable.DirectionalSlider_valueFrom, DEFAULT_VALUE_FROM)
                valueTo = getFloat(R.styleable.DirectionalSlider_valueTo, DEFAULT_VALUE_TO)
                step = getFloat(R.styleable.DirectionalSlider_step, DEFAULT_STEP)
                fontFamily = getString(R.styleable.DirectionalSlider_fontFamily)
                textFormatPattern = getString(R.styleable.DirectionalSlider_textFormatPattern)
                direction = Direction.get(getInt(R.styleable.DirectionalSlider_direction, DEFAULT_DIRECTION_ID))
                renderer = changeDirection(direction)
            }
        }
    }

    init {
        isClickable = true
        isFocusable = true
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = resolveSize(renderer.MIN_WIDTH.dpToPx(context), widthMeasureSpec)
        val height = resolveSize(renderer.MIN_HEIGHT.dpToPx(context), heightMeasureSpec)

        setMeasuredDimension(width, height)
    }


    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        this.h = h.toFloat()
        this.w = w.toFloat()

        with(renderer) {
            base.onBaseSizeChange(h, w, paddingStart, paddingTop, paddingEnd, paddingBottom)
            trackBase.onTrackBaseSizeChange(h, w, paddingStart, paddingTop, paddingEnd, paddingBottom)
            trackActive.onTrackActiveBaseSizeChange(trackBase)
            trackActiveMinStep = onTrackActiveMinStepSizeChange(trackBase)
        }

    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        with(canvas) {
            drawBase()
            drawTrackBase()
            drawTrackActive()
            drawThumb()
            drawValue()
        }
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (event == null) return false
        val axis = if (direction == Direction.HORIZONTAL) event.x else event.y
        val progress = renderer.calculateProgress(axis, trackBase)
        return when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                updateProgress(progress, animate = false)
                true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                updateProgress(progress, animate = true)
                true
            }
            else -> false
        }
    }

    fun setOnValueChangeListener(block: (Float) -> Unit) {
        onValueChangeListener = block
    }

    private fun Canvas.drawBase() {
        rectPaint.color = baseColor
        drawRoundRect(base, cornerRadius, cornerRadius, rectPaint)
    }

    private fun Canvas.drawTrackBase() {
        rectPaint.color = Color.WHITE
        drawRoundRect(trackBase, cornerRadius, cornerRadius, rectPaint)
        rectPaint.color = trackBaseColor
        drawRoundRect(trackBase, cornerRadius, cornerRadius, rectPaint)
    }

    private fun Canvas.drawTrackActive() {
        with(renderer) {
            trackActive.calculateTrackActive(trackBase, currentProgress, trackActiveMinStep)
        }
        rectPaint.color = Color.WHITE
        rectPaint.shader = LinearGradient(
            0f, 0f,
            0f, trackActive.height(),
            Color.RED,
            Color.BLUE,
            Shader.TileMode.CLAMP
        )
        drawRoundRect(trackActive, cornerRadius, cornerRadius, rectPaint)
        rectPaint.shader = null
    }

    private fun Canvas.drawThumb() {
        val dimension = if (direction == Direction.HORIZONTAL) h else w
        val (x, y, radius) = renderer.calculateThumbPosition(dimension, trackActiveMinStep, trackBase, trackActive)
        rectPaint.color = thumbColor
        drawCircle(x, y, radius, rectPaint)
    }

    private fun Canvas.drawValue() {
        textPaint.color = textColor
        fontFamily?.let { textPaint.typeface = Typeface.create(it, Typeface.NORMAL) }
        val value = value.toInt().toString()
        val dimension = if (direction == Direction.HORIZONTAL) h else w
        val (x, y) = renderer.calculateTextPosition(dimension, base, trackBase, textPaint, value, valueTo.toInt().toString(), textFormatPattern)
        drawText(value, x, y, textPaint)
    }

    private fun updateProgress(inputProgress: Float, animate: Boolean = false) {
        val snappedValue = snapToStep(inputProgress, valueFrom, valueTo, step)

        if (animate) {
            val targetProgress = (snappedValue - valueFrom) / (valueTo - valueFrom)
            onValueChangeListener.invoke(snappedValue)
            startUpdateProgressAnimation(currentProgress, targetProgress)
        } else {
            currentProgress = inputProgress
            invalidate()
        }

        value = snappedValue
    }

    private fun startUpdateProgressAnimation(
        start: Float,
        end: Float
    ) {
        changeProgressAnimation?.cancel()
        changeProgressAnimation = ValueAnimator.ofFloat(start, end).apply {
            duration = 300
            interpolator = LinearInterpolator()
            addUpdateListener { animator ->
                currentProgress = (animator.animatedValue as Float)
                invalidate()
            }
        }
        changeProgressAnimation?.start()
    }

    private fun changeDirection(direction: Direction): Renderer {
        return if (direction == Direction.VERTICAL) {
            Renderer.Vertical()
        } else {
            Renderer.Horizontal()
        }
    }


}