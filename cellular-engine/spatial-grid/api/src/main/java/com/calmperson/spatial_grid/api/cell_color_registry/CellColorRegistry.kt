package com.calmperson.spatial_grid.api.cell_color_registry

import com.calmperson.api.gl.color.Color

interface CellColorRegistry {

    companion object {
        const val EMPTY_CELL_COLOR_ID: Int = 255
        const val CELL_COLORS_NUMBER: Int = 256
    }

    fun edit(colorId: Int, color: Color)
    fun fillWithRandomColors()
    fun getColors(): Array<Color>
    fun getRawColors(): IntArray
}