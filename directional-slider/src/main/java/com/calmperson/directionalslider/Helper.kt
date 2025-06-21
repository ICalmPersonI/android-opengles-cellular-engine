package com.calmperson.directionalslider

import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

internal object Helper {

    fun snapToStep(progress: Float, min: Float, max: Float, step: Float): Float {
        val range = max - min
        val rawValue = min + progress * range
        val snapped = round((rawValue - min) / step) * step + min
        return min(max, max(min, snapped))
    }

    fun textSizeBinarySearch(min: Float, max: Float, block: (Float) -> Float): Float {
        var low = min
        var high = max
        var best = low

        while (low <= high) {
            val mid = (low + high) / 2f
            val curr = block(mid)
            if (curr <= max) {
                best = mid
                low = mid + 0.5f
            } else {
                high = mid - 0.5f
            }
        }

        return best
    }

}