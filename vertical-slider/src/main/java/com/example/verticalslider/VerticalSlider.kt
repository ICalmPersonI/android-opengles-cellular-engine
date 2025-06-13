package com.example.verticalslider

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.Interpolator
import android.view.animation.LinearInterpolator
import androidx.core.content.withStyledAttributes
import com.example.verticalslider.Utils.dpToPx
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

class VerticalSlider @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    companion object {
        private const val MIN_SIZE = 100 //dp
        private const val DEFAULT_CORNER_RADIUS = 25f
    }

    private val paint = Paint().apply {
        isAntiAlias = true
    }

    private var h: Float = 0f
    private var w: Float = 0f
    private var base = RectF()
    private var trackBase = RectF()
    private var trackActive = RectF()
    private var trackActiveMarginBottom: Float = 0f
    private var cornerRadius: Float = 100f
    private var globalProgress: Float = 1f

    private var background: Color? = null
    private var baseColor: Color = Color.valueOf(99f, 102f, 106f)
    private var trackBaseColor: Color = Color.valueOf(219f, 226f, 233f)
    private var trackActiveColor: GradientDrawable = GradientDrawable().apply {
        colors = intArrayOf(
            Color.valueOf(255f, 255f, 0f).toArgb(),
            Color.valueOf(0f, 188f, 212f).toArgb(),
            Color.valueOf(238f, 130f, 238f).toArgb(),
        )
        orientation = GradientDrawable.Orientation.TOP_BOTTOM
        gradientType = GradientDrawable.LINEAR_GRADIENT

    }
    private var thumbColor: Color = Color.valueOf(67f, 70f, 75f)

    private var valueFrom: Float = 0f
    private var valueTo: Float = 100f
    private var step: Float = 1f
    private var value: Float = 20f

    private var onValueChangeListener: (Float) -> Unit = { value -> }

    init {
        isClickable = true
        isFocusable = true

        attrs?.let {
            context.withStyledAttributes(it, R.styleable.VerticalSlider) {
                cornerRadius = getDimension(R.styleable.VerticalSlider_cornerRadius, DEFAULT_CORNER_RADIUS)
                value = getFloat(R.styleable.VerticalSlider_value, 0f)
                valueFrom = getFloat(R.styleable.VerticalSlider_valueFrom, 20f)
                valueTo = getFloat(R.styleable.VerticalSlider_valueTo, 100f)
                step = getFloat(R.styleable.VerticalSlider_step, 20f)
            }
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = resolveSize(MIN_SIZE.dpToPx(context), widthMeasureSpec)
        val height = resolveSize(MIN_SIZE.dpToPx(context), heightMeasureSpec)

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
        trackBase.bottom = (h - paddingBottom.toFloat()) - h * 0.05f

        trackActive.left = paddingStart.toFloat() + w * 0.2f
        trackActive.top = paddingTop.toFloat() + h * 0.05f
        trackActive.right = (w - paddingEnd.toFloat()) - w * 0.2f
        trackActive.bottom = (h - paddingBottom.toFloat()) - h * 0.05f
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
        paint.color = Color.BLACK
        drawRoundRect(base, cornerRadius, cornerRadius, paint)
    }

    private fun Canvas.drawTrackBase() {
        paint.color = Color.WHITE
        drawRoundRect(trackBase, cornerRadius, cornerRadius, paint)
    }

    private fun Canvas.drawTrackActive() {
        paint.color = Color.YELLOW
        trackActive.top = trackBase.top + (trackBase.height() - trackActiveMarginBottom) * globalProgress
        drawRoundRect(trackActive, cornerRadius, cornerRadius, paint)
    }

    private fun Canvas.drawThumb() {
        val x = w / 2f
        val thumbRadius = min(trackActiveMarginBottom / 2f, trackBase.width() / 2f)
        val y = trackBase.top + thumbRadius + (trackBase.height() - 2 * thumbRadius) * globalProgress
        paint.color = Color.WHITE
        drawCircle(x, y, thumbRadius * 0.6f, paint)
    }

    private fun Canvas.drawValue() {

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