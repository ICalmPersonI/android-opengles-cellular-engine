package com.example.verticalslider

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
import com.example.verticalslider.Helper.calculateTextSize
import com.example.verticalslider.Helper.snapToStep
import com.example.verticalslider.Utils.dpToPx
import com.google.android.material.color.MaterialColors
import kotlin.math.max
import kotlin.math.min

class VerticalSlider : View {

    companion object {
        private const val MIN_WIDTH = 56 //dp
        private const val MIN_HEIGHT = 500 //dp
        private const val DEFAULT_CORNER_RADIUS = 25f
        private const val DEFAULT_VALUE = 0f
        private const val DEFAULT_VALUE_FROM = 0f
        private const val DEFAULT_VALUE_TO = 10f
        private const val DEFAULT_STEP = 1f
        private const val TRACK_BASE_COLOR_ALPHA = 155

        private const val MIN_PROGRESS = 0f
        private const val MAX_PROGRESS = 1f
    }

    private var h: Float = 0f
    private var w: Float = 0f


    private val rectPaint = Paint().apply { isAntiAlias = true }
    private val base = RectF()
    private val trackBase = RectF()
    private val trackActive = RectF()
    private var cornerRadius: Float = DEFAULT_CORNER_RADIUS
    private var trackActiveMinStepSize: Float = 0f

    private var currentProgress: Float = MIN_PROGRESS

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
            context.withStyledAttributes(it, R.styleable.VerticalSlider) {
                cornerRadius = getDimension(R.styleable.VerticalSlider_cornerRadius, DEFAULT_CORNER_RADIUS)
                value = getFloat(R.styleable.VerticalSlider_value, DEFAULT_VALUE)
                valueFrom = getFloat(R.styleable.VerticalSlider_valueFrom, DEFAULT_VALUE_FROM)
                valueTo = getFloat(R.styleable.VerticalSlider_valueTo, DEFAULT_VALUE_TO)
                step = getFloat(R.styleable.VerticalSlider_step, DEFAULT_STEP)
                fontFamily = getString(R.styleable.VerticalSlider_fontFamily)
                textFormatPattern = getString(R.styleable.VerticalSlider_textFormatPattern)
            }
        }
    }

    init {
        isClickable = true
        isFocusable = true
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = resolveSize(MIN_WIDTH.dpToPx(context), widthMeasureSpec)
        val height = resolveSize(MIN_HEIGHT.dpToPx(context), heightMeasureSpec)

        setMeasuredDimension(width, height)
    }


    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        this.h = h.toFloat()
        this.w = w.toFloat()

        base.left = paddingStart.toFloat()
        base.top = paddingTop.toFloat()
        base.right = w - paddingEnd.toFloat()
        base.bottom = h - paddingBottom.toFloat()

        trackBase.left = paddingStart + w * 0.2f
        trackBase.top = paddingTop + h * 0.05f
        trackBase.right = (w - paddingEnd) - w * 0.2f
        trackBase.bottom = (h - paddingBottom) - h * 0.15f

        trackActive.left = trackBase.left
        trackActive.top = trackBase.top
        trackActive.right = trackBase.right
        trackActive.bottom = trackBase.bottom
        trackActiveMinStepSize = min(trackBase.height() * 0.2f, trackBase.width())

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
        val y = event.y
        val progress = (1f - (y - trackBase.top) / trackBase.height()).coerceIn(MIN_PROGRESS, MAX_PROGRESS)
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
        trackActive.top = trackBase.bottom - max(trackBase.height() * currentProgress, trackActiveMinStepSize)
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
        val x = w / 2f
        val thumbRadius = min(trackActiveMinStepSize / 2f, trackBase.width() / 2f)
        val y = trackActive.top + thumbRadius
        rectPaint.color = thumbColor
        drawCircle(x, y, thumbRadius * 0.6f, rectPaint)
    }

    private fun Canvas.drawValue() {
        with(textPaint) {
            color = textColor

            val maxValue = valueTo.toInt().toString().apply { textFormatPattern?.let { this.format(it) } }
            textSize = calculateTextSize(
                text = maxValue,
                maxHeight = (base.bottom - trackBase.bottom) * 0.75f,
                maxWidth = (base.right - base.left) * 0.75f,
                paint = textPaint
            )

            fontFamily?.let { typeface = Typeface.create(it, Typeface.NORMAL) }
        }

        val value = value.toInt().toString().apply { textFormatPattern?.let { this.format(it) } }
        val textWidth = textPaint.measureText(value)
        val metrics = textPaint.fontMetrics
        val textHeight = metrics.descent - metrics.ascent
        val x = (w - textWidth) / 2f
        val y = base.bottom - (base.bottom - trackBase.bottom - textHeight / 2) / 2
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


}