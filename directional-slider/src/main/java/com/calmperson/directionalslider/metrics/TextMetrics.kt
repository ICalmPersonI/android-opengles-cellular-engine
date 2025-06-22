package com.calmperson.directionalslider.metrics

import android.graphics.Paint
import com.calmperson.directionalslider.Helper.textSizeBinarySearch

internal sealed class TextMetrics {

    companion object {
        private const val TEXT_MAX_WIDTH_SCALE = 0.75f
        private const val TEXT_MAX_HEIGHT_SCALE = 0.75f
    }

    abstract fun textPosition(
        paint: Paint,
        outerBounds: Bounds, innerBounds: Bounds,
        center: Float,
        text: String
    ): Pair<Float, Float>

    abstract fun textSize(paint: Paint, text: String, outerBounds: Bounds, innerBounds: Bounds): Float

    class Vertical : TextMetrics() {

        override fun textPosition(
            paint: Paint,
            outerBounds: Bounds, innerBounds: Bounds,
            center: Float,
            text: String
        ): Pair<Float, Float> {
            val textWidth = paint.measureText(text)
            val metrics = paint.fontMetrics
            val textHeight = metrics.descent - metrics.ascent
            val x = (center - textWidth / 2)
            val y = outerBounds.bottom - (outerBounds.bottom - innerBounds.bottom - textHeight / 2) / 2
            return x to y
        }

        override fun textSize(paint: Paint, text: String, outerBounds: Bounds, innerBounds: Bounds,): Float {
            val bestSizeForHeight = textSizeBinarySearch(
                min = 1f,
                max = (outerBounds.bottom - innerBounds.bottom) * TEXT_MAX_HEIGHT_SCALE,
                evaluateTextSize = { mid ->
                    paint.textSize = mid
                    val metrics = paint.fontMetrics
                    metrics.descent - metrics.ascent
                }
            )

            return textSizeBinarySearch(
                min = 1f,
                max = bestSizeForHeight,
                evaluateTextSize = { mid ->
                    paint.textSize = mid
                    paint.measureText(text)
                }
            )
        }

    }

    class Horizontal : TextMetrics() {

        override fun textPosition(
            paint: Paint,
            outerBounds: Bounds, innerBounds: Bounds,
            center: Float,
            text: String
        ): Pair<Float, Float> {
            val textWidth = paint.measureText(text)
            val metrics = paint.fontMetrics
            val textHeight = metrics.descent - metrics.ascent
            val x = outerBounds.end - ((outerBounds.end - innerBounds.end) / 2) - textWidth / 2
            val y = (center * 2 + textHeight / 2) / 2
            return x to y
        }

        override fun textSize(paint: Paint, text: String, outerBounds: Bounds, innerBounds: Bounds): Float {
            val bestSizeForWidth = textSizeBinarySearch(
                min = 1f,
                max = (outerBounds.end - innerBounds.end) * TEXT_MAX_WIDTH_SCALE,
                evaluateTextSize = { mid ->
                    paint.textSize = mid
                    paint.measureText(text)
                }
            )

            return textSizeBinarySearch(
                min = 1f,
                max = bestSizeForWidth,
                evaluateTextSize = { mid ->
                    paint.textSize = mid
                    val metrics = paint.fontMetrics
                    metrics.descent - metrics.ascent
                }
            )
        }

    }

}