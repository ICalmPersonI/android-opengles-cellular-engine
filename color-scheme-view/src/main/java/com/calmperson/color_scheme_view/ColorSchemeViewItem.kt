package com.calmperson.color_scheme_view

internal data class ColorSchemeViewItem(
    val id: Int,
    val color: Int,
    val bounds: ColorSchemeViewItemBounds,
    var rippleProgress: Float = 0f
)