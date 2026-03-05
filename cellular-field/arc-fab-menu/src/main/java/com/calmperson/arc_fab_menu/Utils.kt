package com.calmperson.arc_fab_menu

import android.content.Context

internal object Utils {

    fun Int.dpToPx(context: Context): Int {
        return (this * context.resources.displayMetrics.density).toInt()
    }

}