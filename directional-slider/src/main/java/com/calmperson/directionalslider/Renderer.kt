package com.calmperson.directionalslider

import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.max
import kotlin.math.min


internal sealed class Renderer {

    companion object {
        const val MIN_PROGRESS = 0f
        const val MAX_PROGRESS = 1f

        private const val TRACK_ACTIVE_MIN_STEP_SCALE = 0.2f

        private const val THUMB_RADIUS_SCALE = 0.6f

        private const val TEXT_MAX_WIDTH_SCALE = 0.75f
        private const val TEXT_MAX_HEIGHT_SCALE = 0.75f
    }

    abstract val MIN_WIDTH: Int
    abstract val MIN_HEIGHT: Int

    abstract fun RectF.onTrackBaseSizeChange(h: Int, w: Int, paddingStart: Int, paddingTop: Int, paddingEnd: Int, paddingBottom: Int)
    abstract fun onTrackActiveMinStepSizeChange(trackBase: RectF): Float
    abstract fun calculateProgress(y: Float, trackBase: RectF): Float
    abstract fun RectF.calculateTrackActive(trackBase: RectF, currentProgress: Float, trackActiveMinStep: Float)
    abstract fun calculateThumbPosition(w: Float, trackActiveMinStep: Float, trackBase: RectF, trackActive: RectF): Triple<Float, Float, Float>
    abstract fun calculateTextPosition(w: Float, base: RectF, trackBase: RectF, textPaint: Paint, value: String, maxValue: String, textFormatPattern: String?): Pair<Float, Float>


    fun RectF.onBaseSizeChange(h: Int, w: Int, paddingStart: Int, paddingTop: Int, paddingEnd: Int, paddingBottom: Int) {
        left = paddingStart.toFloat()
        top = paddingTop.toFloat()
        right = w - paddingEnd.toFloat()
        bottom = h - paddingBottom.toFloat()
    }
    fun RectF.onTrackActiveBaseSizeChange(trackBase: RectF) {
        left = trackBase.left
        top = trackBase.top
        right = trackBase.right
        bottom = trackBase.bottom
    }

    protected abstract fun calculateTextSize(text: String, maxHeight: Float, maxWidth: Float, paint: Paint): Float
    protected fun formatValue(value: String, pattern: String?): String {
        return pattern?.let { String.format(it, value.toInt()) } ?: value
    }

    class Vertical : Renderer() {

        companion object {
            private const val TRACK_BASE_LEFT_SCALE = 0.2f
            private const val TRACK_BASE_TOP_SCALE = 0.05f
            private const val TRACK_BASE_END_SCALE = 0.2f
            private const val TRACK_BASE_BOTTOM_SCALE = 0.15f
        }

        override val MIN_WIDTH: Int = 80 //dp
        override val MIN_HEIGHT: Int = 500 //dp

        override fun RectF.onTrackBaseSizeChange(
            h: Int, w: Int,
            paddingStart: Int, paddingTop: Int, paddingEnd: Int, paddingBottom: Int
        ) {
            left = paddingStart + w * TRACK_BASE_LEFT_SCALE
            top = paddingTop + h * TRACK_BASE_TOP_SCALE
            right = (w - paddingEnd) - w * TRACK_BASE_END_SCALE
            bottom = (h - paddingBottom) - h * TRACK_BASE_BOTTOM_SCALE
        }

        override fun onTrackActiveMinStepSizeChange(trackBase: RectF): Float {
            return min(trackBase.height() * TRACK_ACTIVE_MIN_STEP_SCALE, trackBase.width())
        }

        override fun calculateProgress(axis: Float, trackBase: RectF): Float {
            return (1f - (axis - trackBase.top) / trackBase.height()).coerceIn(MIN_PROGRESS, MAX_PROGRESS)
        }

        override fun RectF.calculateTrackActive(trackBase: RectF, currentProgress: Float, trackActiveMinStep: Float) {
            top = trackBase.bottom - max(trackBase.height() * currentProgress, trackActiveMinStep)
        }

        override fun calculateThumbPosition(dimension: Float, trackActiveMinStep: Float, trackBase: RectF, trackActive: RectF): Triple<Float, Float, Float> {
            val thumbRadius = min(trackActiveMinStep / 2f, trackBase.width() / 2f) * THUMB_RADIUS_SCALE
            val x = dimension / 2f
            val y = trackActive.top + thumbRadius
            return Triple(x, y, thumbRadius)
        }

        override fun calculateTextPosition(w: Float, base: RectF, trackBase: RectF, textPaint: Paint, value: String, maxValue: String, textFormatPattern: String?): Pair<Float, Float> {
            with(textPaint) {

                textSize = calculateTextSize(
                    text = formatValue(maxValue, textFormatPattern),
                    maxHeight = (base.bottom - trackBase.bottom) * TEXT_MAX_HEIGHT_SCALE,
                    maxWidth = (base.right - base.left) * TEXT_MAX_WIDTH_SCALE,
                    paint = textPaint
                )

            }

            val value = formatValue(value.toInt().toString(), textFormatPattern)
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

        companion object {
            private const val TRACK_BASE_LEFT_SCALE = 0.05f
            private const val TRACK_BASE_TOP_SCALE = 0.2f
            private const val TRACK_BASE_END_SCALE = 0.15f
            private const val TRACK_BASE_BOTTOM_SCALE = 0.2f
        }

        override val MIN_WIDTH: Int = 300 //dp
        override val MIN_HEIGHT: Int = 80 //dp

        override fun RectF.onTrackBaseSizeChange(
            h: Int,
            w: Int,
            paddingStart: Int,
            paddingTop: Int,
            paddingEnd: Int,
            paddingBottom: Int
        ) {
            left = paddingStart + w * TRACK_BASE_LEFT_SCALE
            top = paddingTop + h * TRACK_BASE_TOP_SCALE
            right = (w - paddingEnd) - w * TRACK_BASE_END_SCALE
            bottom = (h - paddingBottom) - h * TRACK_BASE_BOTTOM_SCALE
        }

        override fun onTrackActiveMinStepSizeChange(trackBase: RectF): Float {
            return min(trackBase.width() * TRACK_ACTIVE_MIN_STEP_SCALE, trackBase.height())
        }

        override fun calculateProgress(axis: Float, trackBase: RectF): Float {
            return (1f - (axis - trackBase.left) / trackBase.width()).coerceIn(MIN_PROGRESS, MAX_PROGRESS)
        }

        override fun RectF.calculateTrackActive(
            trackBase: RectF,
            currentProgress: Float,
            trackActiveMinStep: Float
        ) {
            left = trackBase.right - max(trackBase.width() * currentProgress, trackActiveMinStep)
        }

        override fun calculateThumbPosition(
            dimension: Float,
            trackActiveMinStep: Float,
            trackBase: RectF,
            trackActive: RectF
        ): Triple<Float, Float, Float> {
            val thumbRadius = min(trackActiveMinStep / 2f, trackBase.height() / 2f)
            val x = trackActive.left + thumbRadius
            val y = dimension / 2f
            return Triple(x, y, thumbRadius * THUMB_RADIUS_SCALE)
        }

        override fun calculateTextPosition(
            demension: Float,
            base: RectF,
            trackBase: RectF,
            textPaint: Paint,
            value: String,
            maxValue: String,
            textFormatPattern: String?
        ): Pair<Float, Float> {
            with(textPaint) {

                textSize = calculateTextSize(
                    text = maxValue.apply { textFormatPattern?.let { this.format(it) } },
                    maxHeight = (base.bottom - base.top) * TEXT_MAX_HEIGHT_SCALE,
                    maxWidth = (base.right - trackBase.right) * TEXT_MAX_WIDTH_SCALE,
                    paint = textPaint
                )

            }

            val value = value.toInt().toString().apply { textFormatPattern?.let { this.format(it) } }
            val textWidth = textPaint.measureText(value)
            val metrics = textPaint.fontMetrics
            val textHeight = metrics.descent - metrics.ascent
            val x = base.right - ((base.right - trackBase.right) / 2) - textWidth / 2
            val y = (demension + textHeight / 2) / 2
            return x to y
        }

        override fun calculateTextSize(
            text: String,
            maxHeight: Float,
            maxWidth: Float,
            paint: Paint
        ): Float {
            var low = 1f
            var high = maxWidth
            var best = low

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

            low = 1f
            high = best
            best = low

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

            return best
        }

    }
}