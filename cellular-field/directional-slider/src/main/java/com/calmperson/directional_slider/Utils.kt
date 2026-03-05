package com.calmperson.directional_slider

import android.content.Context
import android.graphics.RectF
import com.calmperson.directional_slider.metrics.Bounds

object Utils {

    fun Int.dpToPx(context: Context): Int {
        return (this * context.resources.displayMetrics.density).toInt()
    }

    fun RectF.apply(bounds: Bounds) {
        left = bounds.start; top = bounds.top; right = bounds.end; bottom = bounds.bottom
    }

    fun RectF.toBounds(): Bounds {
        return Bounds(left, top, right, bottom)
    }

    fun formatValue(value: String, pattern: String?): String {
        return pattern?.let { String.format(it, value.toInt()) } ?: value
    }

    fun Float.percent(from: Float): Float {
        return this / from
    }

}