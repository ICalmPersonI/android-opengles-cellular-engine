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

}