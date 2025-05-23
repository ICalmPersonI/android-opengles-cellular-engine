package com.calmperson.arcfabmenu

import android.content.res.ColorStateList
import android.graphics.drawable.Drawable

data class FabButtonInfo(
    val icon: Drawable,
    val iconTint: ColorStateList? = null,
    val backgroundTint: ColorStateList? = null,
    val rippleColor: ColorStateList? = null
)