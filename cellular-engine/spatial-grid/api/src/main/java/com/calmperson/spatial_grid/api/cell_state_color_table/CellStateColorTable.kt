package com.calmperson.spatial_grid.api.cell_state_color_table

import com.calmperson.api.gl.color.Color

interface CellStateColorTable {

    companion object {
        const val EMPTY_CELL_COLOR_ID: Int = 255
    }

    fun edit(colorId: Int, color: Color)
    fun fillWithRandomColors()
    fun getColors(): Array<Color>
    fun getRawColors(): IntArray
}