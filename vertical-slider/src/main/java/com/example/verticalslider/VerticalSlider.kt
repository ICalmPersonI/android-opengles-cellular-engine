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
import com.example.verticalslider.Utils.dpToPx
import com.google.android.material.color.MaterialColors
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

class VerticalSlider : View {

    companion object {
        private const val MIN_WIDTH = 100 //dp
        private const val MIN_HEIGHT = 500 //dp
        private const val DEFAULT_CORNER_RADIUS = 25f
    }

    private var h: Float = 0f
    private var w: Float = 0f

    private val rectPaint = Paint().apply { isAntiAlias = true }
    private val base = RectF()
    private val trackBase = RectF()
    private val trackActive = RectF()
    private var trackActiveMarginBottom: Float = 0f
    private var cornerRadius: Float = 100f
    private var globalProgress: Float = 1f

    private val textPaint = Paint().apply { isAntiAlias = true }
    private var fontFamily: String? = null
    private var textFormatPattern: String? = null

    private var textColor: Int = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnPrimary)
    private var baseColor: Int = MaterialColors.getColor(this, com.google.android.material.R.attr.colorPrimary)
    private var trackBaseColor: Int = ColorUtils.setAlphaComponent(
        MaterialColors.getColor(this, com.google.android.material.R.attr.colorPrimary), 150
    )
    private var thumbColor: Int = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnPrimary)

    private var valueFrom: Float = 0f
    private var valueTo: Float = 100f
    private var step: Float = 1f
    private var value: Float = 20f

    private var onValueChangeListener: (Float) -> Unit = { value -> }

    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet? = null) : super(context, attrs) {
        attrs?.let {
            context.withStyledAttributes(it, R.styleable.VerticalSlider) {
                cornerRadius = getDimension(R.styleable.VerticalSlider_cornerRadius, DEFAULT_CORNER_RADIUS)
                value = getFloat(R.styleable.VerticalSlider_value, 0f)
                valueFrom = getFloat(R.styleable.VerticalSlider_valueFrom, 20f)
                valueTo = getFloat(R.styleable.VerticalSlider_valueTo, 100f)
                step = getFloat(R.styleable.VerticalSlider_step, 20f)
                fontFamily = getString(R.styleable.VerticalSlider_fontFamily)
                textFormatPattern = getString(R.styleable.VerticalSlider_textFormatPattern)
            }
        }
    }

    constructor(
        cornerRadius: Float = DEFAULT_CORNER_RADIUS,
        value: Float = 0f,
        valueFrom: Float = 20f,
        valueTo: Float = 100f,
        step: Float = 20f,
        context: Context
    ) : super(context) {
        this.cornerRadius = cornerRadius
        this.value = value
        this.valueFrom = valueFrom
        this.valueTo = valueTo
        this.step = step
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

        trackBase.left = paddingStart.toFloat() + w * 0.2f
        trackBase.top = paddingTop.toFloat() + h * 0.05f
        trackBase.right = (w - paddingEnd.toFloat()) - w * 0.2f
        trackBase.bottom = (h - paddingBottom.toFloat()) - h * 0.15f

        trackActive.left = trackBase.left
        trackActive.top = trackBase.top
        trackActive.right = trackBase.right
        trackActive.bottom = trackBase.bottom
        trackActiveMarginBottom = min(trackBase.height() * 0.2f, trackBase.width())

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
        if (y < trackBase.top || y > trackBase.bottom) return false
        val progress = (y - trackBase.top) / trackBase.height()
        if (progress > 1f) return false
        return when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                value = snapToStep(progress, valueFrom, valueTo, step)
                val newGlobalProgress = (value - valueFrom) / (valueTo - valueFrom)
                startTrackActiveAnimation(globalProgress, newGlobalProgress)
                onValueChangeListener.invoke(value)
                true
            }
            else -> false
        }
    }

    private fun snapToStep(progress: Float, min: Float, max: Float, step: Float): Float {
        val range = max - min
        val rawValue = min + progress * range
        val snapped = round((rawValue - min) / step) * step + min
        return min(max, max(min, snapped))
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
        trackActive.top = trackBase.top + (trackBase.height() - trackActiveMarginBottom) * globalProgress
        rectPaint.color = Color.WHITE
        rectPaint.shader = LinearGradient(
            0f, 0f,
            trackActive.height(), 0f,
            Color.RED,
            Color.BLUE,
            Shader.TileMode.CLAMP
        )
        drawRoundRect(trackActive, cornerRadius, cornerRadius, rectPaint)
        rectPaint.shader = null
    }

    private fun Canvas.drawThumb() {
        val x = w / 2f
        val thumbRadius = min(trackActiveMarginBottom / 2f, trackBase.width() / 2f)
        val y = trackBase.top + thumbRadius + (trackBase.height() - 2 * thumbRadius) * globalProgress
        rectPaint.color = thumbColor
        drawCircle(x, y, thumbRadius * 0.6f, rectPaint)
    }

    private fun Canvas.drawValue() {
        textPaint.color = textColor
        val rawText = value.toInt().toString()
        val text = textFormatPattern?.let { rawText.format(rawText) } ?: rawText
        textPaint.textSize = calculateTextSize(
            text = textFormatPattern?.let { valueTo.toInt().toString().format(rawText) } ?: valueTo.toInt().toString(),
            maxHeight = (base.bottom - trackBase.bottom) * 0.75f,
            maxWidth = (base.right - base.left) * 0.75f,
            paint = textPaint
        )
        fontFamily?.let { textPaint.typeface = Typeface.create(it, Typeface.NORMAL) }
        val textWidth = textPaint.measureText(text)
        val metrics = textPaint.fontMetrics
        val textHeight = metrics.descent - metrics.ascent
        val x = (w - textWidth) / 2f
        val y = base.bottom - (base.bottom - trackBase.bottom - textHeight / 2) / 2
        drawText(text, x, y, textPaint)
    }

    private fun startTrackActiveAnimation(
        start: Float,
        end: Float
    ) {
        ValueAnimator.ofFloat(start, end).apply {
            duration = 200
            interpolator = LinearInterpolator()
            addUpdateListener { animator ->
                globalProgress = (animator.animatedValue as Float)
                invalidate()
            }
        }.start()
    }


}