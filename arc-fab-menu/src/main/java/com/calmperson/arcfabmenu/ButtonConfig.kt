package com.calmperson.arcfabmenu

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.drawable.Drawable
import android.widget.FrameLayout.LayoutParams
import com.google.android.material.floatingactionbutton.FloatingActionButton

data class ButtonConfig(
    val icon: Drawable?,
    val onClick: () -> Unit,
    val iconTint: ColorStateList? = null,
    val backgroundTint: ColorStateList? = null,
    val rippleColor: ColorStateList? = null
) {
    companion object {
        fun ButtonConfig.createFloatActionButton(context: Context, size: Int): FloatingActionButton {
            return FloatingActionButton(context).apply {
                layoutParams = LayoutParams(size, size)
                this@createFloatActionButton.icon?.let { setImageDrawable(it) }
                this@createFloatActionButton.iconTint?.let { imageTintList = it }
                this@createFloatActionButton.backgroundTint?.let { backgroundTintList = it }
                this@createFloatActionButton.rippleColor?.let { setRippleColor(it) }
            }
        }
    }

}