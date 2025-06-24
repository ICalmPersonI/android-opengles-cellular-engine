package com.calmperson.arcfabmenu

import android.content.Context

internal object Utils {

    fun Int.dpToPx(context: Context): Int {
        return (this * context.resources.displayMetrics.density).toInt()
    }

}