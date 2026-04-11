package com.calmperson.cellular_field_fragment.cell_state_picker

data class CellStatePickerItemBounds(
    val left: Int, val top: Int, val right: Int, val bottom: Int
) {
    fun getCenterX(): Float = (left + right) / 2f
    fun getCenterY(): Float = (top + bottom) / 2f

    fun getWidth(): Int = right - left
    fun getHeight(): Int = bottom - top
}