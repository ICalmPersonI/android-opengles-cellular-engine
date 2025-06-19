package com.calmperson.directionalslider

import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.max
import kotlin.math.min


internal sealed class Renderer {

    companion object {
        const val MIN_PROGRESS = 0f
        const val MAX_PROGRESS = 1f
    }

    abstract val MIN_WIDTH: Int //dp
    abstract val MIN_HEIGHT: Int //dp

    abstract fun RectF.onBaseSizeChange(h: Int, w: Int, paddingStart: Int, paddingTop: Int, paddingEnd: Int, paddingBottom: Int)
    abstract fun RectF.onTrackBaseSizeChange(h: Int, w: Int, paddingStart: Int, paddingTop: Int, paddingEnd: Int, paddingBottom: Int)
    abstract fun RectF.onTrackActiveBaseSizeChange(trackBase: RectF)
    abstract fun onTrackActiveMinStepSizeChange(trackBase: RectF): Float
    abstract fun calculateProgress(y: Float, trackBase: RectF): Float
    abstract fun RectF.calculateTrackActive(trackBase: RectF, currentProgress: Float, trackActiveMinStep: Float)
    abstract fun calculateThumbPosition(w: Float, trackActiveMinStep: Float, trackBase: RectF, trackActive: RectF): Triple<Float, Float, Float>
    abstract fun calculateTextPosition(w: Float, base: RectF, trackBase: RectF, textPaint: Paint, value: String, maxValue: String, textFormatPattern: String?): Pair<Float, Float>
    protected abstract fun calculateTextSize(text: String, maxHeight: Float, maxWidth: Float, paint: Paint): Float

    class Vertical : Renderer() {

        override val MIN_WIDTH: Int = 56
        override val MIN_HEIGHT: Int = 500


        override fun RectF.onBaseSizeChange(
            h: Int, w: Int,
            paddingStart: Int, paddingTop: Int, paddingEnd: Int, paddingBottom: Int
        ) {
            left = paddingStart.toFloat()
            top = paddingTop.toFloat()
            right = w - paddingEnd.toFloat()
            bottom = h - paddingBottom.toFloat()
        }

        override fun RectF.onTrackBaseSizeChange(
            h: Int, w: Int,
            paddingStart: Int, paddingTop: Int, paddingEnd: Int, paddingBottom: Int
        ) {
            left = paddingStart + w * 0.2f
            top = paddingTop + h * 0.05f
            right = (w - paddingEnd) - w * 0.2f
            bottom = (h - paddingBottom) - h * 0.15f
        }

        override fun RectF.onTrackActiveBaseSizeChange(trackBase: RectF) {
            left = trackBase.left
            top = trackBase.top
            right = trackBase.right
            bottom = trackBase.bottom
        }

        override fun onTrackActiveMinStepSizeChange(trackBase: RectF): Float {
            return min(trackBase.height() * 0.2f, trackBase.width())
        }

        override fun calculateProgress(y: Float, trackBase: RectF): Float {
            return (1f - (y - trackBase.top) / trackBase.height()).coerceIn(MIN_PROGRESS, MAX_PROGRESS)
        }

        override fun RectF.calculateTrackActive(trackBase: RectF, currentProgress: Float, trackActiveMinStep: Float) {
            top = trackBase.bottom - max(trackBase.height() * currentProgress, trackActiveMinStep)
        }

        override fun calculateThumbPosition(w: Float, trackActiveMinStep: Float, trackBase: RectF, trackActive: RectF): Triple<Float, Float, Float> {
            val x = w / 2f
            val thumbRadius = min(trackActiveMinStep / 2f, trackBase.width() / 2f)
            val y = trackActive.top + thumbRadius
            return Triple(x, y, thumbRadius * 0.6f)
        }

        override fun calculateTextPosition(w: Float, base: RectF, trackBase: RectF, textPaint: Paint, value: String, maxValue: String, textFormatPattern: String?): Pair<Float, Float> {
            with(textPaint) {

                textSize = calculateTextSize(
                    text = maxValue.apply { textFormatPattern?.let { this.format(it) } },
                    maxHeight = (base.bottom - trackBase.bottom) * 0.75f,
                    maxWidth = (base.right - base.left) * 0.75f,
                    paint = textPaint
                )

            }

            val value = value.toInt().toString().apply { textFormatPattern?.let { this.format(it) } }
            val textWidth = textPaint.measureText(value)
            val metrics = textPaint.fontMetrics
            val textHeight = metrics.descent - metrics.ascent
            val x = (w - textWidth) / 2f
            val y = base.bottom - (base.bottom - trackBase.bottom - textHeight / 2) / 2
            return x to y
        }

        override fun calculateTextSize(text: String, maxHeight: Float, maxWidth: Float, paint: Paint): Float {
            var low = 1f
            var high = maxHeight
            var best = low

            while (low <= high) {
                val mid = (low + high) / 2f
                paint.textSize = mid
                val metrics = paint.fontMetrics
                val height = metrics.descent - metrics.ascent

                if (height <= maxHeight) {
                    best = mid
                    low = mid + 0.5f
                } else {
                    high = mid - 0.5f
                }
            }

            low = 1f
            high = best
            best = low

            while (low <= high) {
                val mid = (low + high) / 2f
                paint.textSize = mid
                val width = paint.measureText(text)

                if (width <= maxWidth) {
                    best = mid
                    low = mid + 0.5f
                } else {
                    high = mid - 0.5f
                }
            }

            return best
        }
    }

    class Horizontal : Renderer() {

        override val MIN_WIDTH: Int = 300
        override val MIN_HEIGHT: Int = 56

        override fun RectF.onBaseSizeChange(
            h: Int,
            w: Int,
            paddingStart: Int,
            paddingTop: Int,
            paddingEnd: Int,
            paddingBottom: Int
        ) {
            TODO("Not yet implemented")
        }

        override fun RectF.onTrackBaseSizeChange(
            h: Int,
            w: Int,
            paddingStart: Int,
            paddingTop: Int,
            paddingEnd: Int,
            paddingBottom: Int
        ) {
            TODO("Not yet implemented")
        }

        override fun RectF.onTrackActiveBaseSizeChange(trackBase: RectF) {
            TODO("Not yet implemented")
        }

        override fun onTrackActiveMinStepSizeChange(trackBase: RectF): Float {
            TODO("Not yet implemented")
        }

        override fun calculateProgress(
            y: Float,
            trackBase: RectF
        ): Float {
            TODO("Not yet implemented")
        }

        override fun RectF.calculateTrackActive(
            trackBase: RectF,
            currentProgress: Float,
            trackActiveMinStep: Float
        ) {
            TODO("Not yet implemented")
        }

        override fun calculateThumbPosition(
            w: Float,
            trackActiveMinStep: Float,
            trackBase: RectF,
            trackActive: RectF
        ): Triple<Float, Float, Float> {
            TODO("Not yet implemented")
        }

        override fun calculateTextPosition(
            w: Float,
            base: RectF,
            trackBase: RectF,
            textPaint: Paint,
            value: String,
            maxValue: String,
            textFormatPattern: String?
        ): Pair<Float, Float> {
            TODO("Not yet implemented")
        }

        override fun calculateTextSize(
            text: String,
            maxHeight: Float,
            maxWidth: Float,
            paint: Paint
        ): Float {
            TODO("Not yet implemented")
        }

    }
}