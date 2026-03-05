package com.calmperson.arc_fab_menu

import android.content.res.ColorStateList
import android.graphics.drawable.Drawable

data class ButtonInfo(
    val icon: Drawable,
    val iconTint: ColorStateList? = null,
    val backgroundTint: ColorStateList? = null,
    val rippleColor: ColorStateList? = null
)