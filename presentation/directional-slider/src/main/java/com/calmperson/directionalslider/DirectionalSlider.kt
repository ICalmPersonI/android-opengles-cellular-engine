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
import com.calmperson.directionalslider.Utils.toBounds
import com.calmperson.directionalslider.Utils.apply
import com.calmperson.directionalslider.Utils.formatValue
import com.calmperson.directionalslider.Utils.percent
import com.calmperson.directionalslider.metrics.TextMetrics
import com.calmperson.directionalslider.metrics.ViewMetrics
import com.calmperson.directionalslider.metrics.ViewMetrics.Companion.MAX_PROGRESS
import com.calmperson.directionalslider.metrics.ViewMetrics.Companion.MIN_PROGRESS
import com.calmperson.verticalslider.R
import com.google.android.material.color.MaterialColors

class DirectionalSlider : View {

    companion object {
        private val TAG = DirectionalSlider::class.simpleName

        private const val DEFAULT_DIRECTION_ID = 1

        private const val DEFAULT_CORNER_RADIUS = 25f
        private const val DEFAULT_VALUE_FROM = 0f
        private const val DEFAULT_VALUE_TO = 10f
        private const val DEFAULT_STEP = 1f

        private const val TRACK_BASE_COLOR_ALPHA = 155
    }

    private var direction: Direction = Direction.get(DEFAULT_DIRECTION_ID)
    private var viewMetrics: ViewMetrics = changeViewMetrics(direction)
    private var textMetrics: TextMetrics = changeTextMetrics(direction)

    private var h: Float = 0f
    private var w: Float = 0f

    private val rectPaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
    }
    private val base = RectF()
    private val trackBase = RectF()
    private val trackActive = RectF()
    private var trackActiveMinStep: Float = 0f
    private var cornerRadius: Float = DEFAULT_CORNER_RADIUS

    private var currentProgress: Float = MIN_PROGRESS

    private val textPaint = Paint().apply { isAntiAlias = true }
    private var fontFamily: String? = null
    private var textFormatPattern: String? = null
    private var prevTextWidth: Float = 0f
    private var textSize: Float = 0f

    private val colorPrimary = MaterialColors.getColor(this, com.google.android.material.R.attr.colorPrimary)
    private val colorOnPrimary = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnPrimary)
    private val colorSecondary = MaterialColors.getColor(this, com.google.android.material.R.attr.colorSecondary)
    private val colorTertiary = MaterialColors.getColor(this, com.google.android.material.R.attr.colorTertiary)

    private var textColor: Int = colorOnPrimary
    private var baseColor: Int = colorPrimary
    private var trackBaseColor: Int = ColorUtils.setAlphaComponent(colorPrimary, TRACK_BASE_COLOR_ALPHA)
    private var trackActiveShader: LinearGradient = updateTrackActiveShader(direction)
    private var thumbColor: Int = colorOnPrimary

    private var valueFrom: Float = DEFAULT_VALUE_FROM
    private var valueTo: Float = DEFAULT_VALUE_TO
    private var step: Float = DEFAULT_STEP
    private var value: Float = valueFrom

    private var onValueChangeListener: (Float) -> Unit = { value -> }

    private var changeProgressAnimation: ValueAnimator? = null

    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet? = null) : super(context, attrs) {
        attrs?.let {
            context.withStyledAttributes(it, R.styleable.DirectionalSlider) {
                cornerRadius = getDimension(R.styleable.DirectionalSlider_cornerRadius, DEFAULT_CORNER_RADIUS)
                step = getFloat(R.styleable.DirectionalSlider_step, DEFAULT_STEP)
                valueFrom = getFloat(R.styleable.DirectionalSlider_valueFrom, DEFAULT_VALUE_FROM)
                valueTo = getFloat(R.styleable.DirectionalSlider_valueTo, DEFAULT_VALUE_TO)
                value = getFloat(R.styleable.DirectionalSlider_value, valueFrom)
                fontFamily = getString(R.styleable.DirectionalSlider_fontFamily)
                textFormatPattern = getString(R.styleable.DirectionalSlider_textFormatPattern)
                direction = Direction.get(getInt(R.styleable.DirectionalSlider_direction, DEFAULT_DIRECTION_ID))
                viewMetrics = changeViewMetrics(direction)
                textMetrics = changeTextMetrics(direction)
            }
        }
    }

    init {
        isClickable = true
        isFocusable = true
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = resolveSize(viewMetrics.MIN_WIDTH.dpToPx(context), widthMeasureSpec)
        val height = resolveSize(viewMetrics.MIN_HEIGHT.dpToPx(context), heightMeasureSpec)

        setMeasuredDimension(width, height)
    }


    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        this.h = h.toFloat()
        this.w = w.toFloat()

        base.apply(viewMetrics.baseSize(h, w, paddingStart, paddingTop, paddingEnd, paddingBottom))
        trackBase.apply(viewMetrics.trackBaseSize(h, w, paddingStart, paddingTop, paddingEnd, paddingBottom))
        trackActive.apply(viewMetrics.trackActiveSize(trackBase.toBounds()))
        trackActiveMinStep = viewMetrics.trackActiveMinStepSize(trackBase.toBounds())

        trackActiveShader = updateTrackActiveShader(direction)

    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        measureText()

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
        val progress = viewMetrics.calculateProgress(axis, trackBase.toBounds(), trackActiveMinStep)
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

    fun setValue(value: Float, animate: Boolean = false) {
        val progress = value.percent(valueFrom - valueTo).coerceIn(MIN_PROGRESS, MAX_PROGRESS)
        updateProgress(progress, animate)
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
        trackActive.apply(viewMetrics.calculateTrackBoundsByProgress(
            trackActive.toBounds(), trackBase.toBounds(), currentProgress, trackActiveMinStep
        ))
        rectPaint.shader = trackActiveShader
        drawRoundRect(trackActive, cornerRadius, cornerRadius, rectPaint)
        rectPaint.shader = null
    }

    private fun Canvas.drawThumb() {
        val (x, y, radius) = viewMetrics.thumbPosition(
            bounds = trackActive.toBounds(),
            center = (if (direction == Direction.HORIZONTAL) h else w) / 2,
            minAvailableSpace = trackActiveMinStep
        )
        rectPaint.color = thumbColor
        drawCircle(x, y, radius, rectPaint)
    }

    private fun Canvas.drawValue() {
        textPaint.color = textColor
        fontFamily?.let { textPaint.typeface = Typeface.create(it, Typeface.NORMAL) }
        textPaint.textSize = textSize
        val text = formatValue(value.toInt().toString(), textFormatPattern)
        val (x, y) = textMetrics.textPosition(
            paint = textPaint,
            outerBounds = base.toBounds(),
            innerBounds = trackBase.toBounds(),
            center = (if (direction == Direction.HORIZONTAL) h else w) / 2,
            text = text,
        )
        drawText(text, x, y, textPaint)
    }

    private fun measureText() {
        val text = value.toInt().toString()
        val textWidth = textPaint.measureText(text)
        if (textWidth != prevTextWidth) {
            prevTextWidth = textWidth
            textSize = textMetrics.textSize(
                paint = textPaint,
                text = formatValue(text, textFormatPattern),
                outerBounds = base.toBounds(),
                innerBounds = trackBase.toBounds()
            )
        }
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

    private fun changeViewMetrics(direction: Direction): ViewMetrics {
        return if (direction == Direction.VERTICAL) {
            ViewMetrics.Vertical()
        } else {
            ViewMetrics.Horizontal()
        }
    }

    private fun changeTextMetrics(direction: Direction): TextMetrics {
        return if (direction == Direction.VERTICAL) {
            TextMetrics.Vertical()
        } else {
            TextMetrics.Horizontal()
        }
    }

    private fun updateTrackActiveShader(direction: Direction): LinearGradient {
        return LinearGradient(
            0f, 0f,
            if (direction == Direction.VERTICAL) 0f else trackBase.width(),
            if (direction == Direction.VERTICAL) trackBase.height() else 0f,
            colorSecondary,
            colorTertiary,
            Shader.TileMode.CLAMP
        )
    }


}