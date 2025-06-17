package com.example.verticalslider

import android.graphics.Paint
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

internal object Helper {

    fun calculateTextSize(text: String, maxHeight: Float, maxWidth: Float, paint: Paint): Float {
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

    fun snapToStep(progress: Float, min: Float, max: Float, step: Float): Float {
        val range = max - min
        val rawValue = min + progress * range
        val snapped = round((rawValue - min) / step) * step + min
        return min(max, max(min, snapped))
    }

}