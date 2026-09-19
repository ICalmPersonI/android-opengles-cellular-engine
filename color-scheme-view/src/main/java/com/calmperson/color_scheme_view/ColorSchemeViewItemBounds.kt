package com.calmperson.color_scheme_view

internal data class ColorSchemeViewItemBounds(
    val left: Int, val top: Int, val right: Int, val bottom: Int
) {
    fun getCenterX(): Float = (left + right) / 2f
    fun getCenterY(): Float = (top + bottom) / 2f

    fun getWidth(): Int = right - left
    fun getHeight(): Int = bottom - top
}