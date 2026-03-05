package com.calmperson.arc_fab_menu

import android.content.Context
import android.content.res.ColorStateList
import android.view.View.GONE
import android.view.View.VISIBLE
import android.widget.FrameLayout.LayoutParams
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton

data class ButtonConfig(
    @DrawableRes val iconId: Int,
    val onClick: () -> Unit,
    val iconTint: ColorStateList? = null,
    val backgroundTint: ColorStateList? = null,
    val rippleColor: ColorStateList? = null
) {
    companion object {
        fun ButtonConfig.createFloatActionButton(context: Context, size: Int, isVisible: Boolean): FloatingActionButton {
            return FloatingActionButton(context).apply {
                layoutParams = LayoutParams(size, size)
                setOnClickListener { this@createFloatActionButton.onClick() }
                setImageDrawable(ContextCompat.getDrawable(context, this@createFloatActionButton.iconId))
                this@createFloatActionButton.iconTint?.let { imageTintList = it }
                this@createFloatActionButton.backgroundTint?.let { backgroundTintList = it }
                this@createFloatActionButton.rippleColor?.let { setRippleColor(it) }
                visibility = if (isVisible) VISIBLE else GONE
            }
        }
    }

}