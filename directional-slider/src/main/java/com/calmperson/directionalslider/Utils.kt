package com.calmperson.directionalslider

import android.content.Context

object Utils {

    fun Int.dpToPx(context: Context): Int {
        return (this * context.resources.displayMetrics.density).toInt()
    }

}