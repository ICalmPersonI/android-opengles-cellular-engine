package com.example.verticalslider

import android.content.Context
import android.graphics.Paint

object Utils {

    fun Int.dpToPx(context: Context): Int {
        return (this * context.resources.displayMetrics.density).toInt()
    }

}