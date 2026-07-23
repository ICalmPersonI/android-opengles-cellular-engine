package com.calmperson.spatial_grid.api.cell_state_color_table

import com.calmperson.api.gl.color.Color

interface CellStateColorTable {

    companion object {
        val STATES_NUMBER = UByte.MAX_VALUE.toInt() + 1
        const val EMPTY_CELL_COLOR_ID: UByte = 255u
    }

    fun setAsRgba(colors: IntArray)
    fun setAsArgb(colors: IntArray)

    fun edit(cellStateId: UByte, color: Color)
    fun fillWith(start: Color, end: Color)
    fun fillWithRandomColors()
    fun getColors(): Array<Color>
    fun getColor(cellStateId: UByte): Color
    fun getAsArgb(): IntArray
    fun getAsRgba(): IntArray
}