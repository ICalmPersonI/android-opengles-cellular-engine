package com.calmperson.directional_slider

import com.calmperson.directional_slider.metrics.ViewMetrics
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

internal object Helper {

    fun snapToStep(progress: Float, min: Float, max: Float, step: Float): Float {
        if (progress > ViewMetrics.MAX_PROGRESS) return max
        if (progress < ViewMetrics.MIN_PROGRESS) return min

        if (step <= 0) throw IllegalArgumentException("Step must be positive.")
        if (min >= max) throw IllegalArgumentException("Min must be lower than max.")

        val range = max - min
        if (step > range) throw IllegalArgumentException("Step must not exceed the range (max - min).")

        val rawValue = min + progress * range
        val snapped = round((rawValue - min) / step) * step + min
        return min(max, max(min, snapped))
    }

    fun textSizeBinarySearch(min: Float, max: Float, evaluateTextSize: (Float) -> Float): Float {
        var low = min
        var high = max
        var best = low

        while (low <= high) {
            val mid = (low + high) / 2f
            val size = evaluateTextSize(mid)
            if (size <= max) {
                best = mid
                low = mid + 0.5f
            } else {
                high = mid - 0.5f
            }
        }

        return best
    }

}