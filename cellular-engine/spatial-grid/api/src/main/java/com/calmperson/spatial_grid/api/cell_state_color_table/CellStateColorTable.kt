package com.calmperson.spatial_grid.api.cell_state_color_table

import com.calmperson.api.gl.color.Color

interface CellStateColorTable {

    companion object {
        /**
         * Array size must be 256 because the last valid index is 255.
         */
        const val STATES_NUMBER = 256
        const val EMPTY_CELL_COLOR_ID: UByte = 255u
    }

    /**
     * Returns a color in ARGB format.
     *
     * @param id color identifier
     * @return color value in ARGB format
     */
    fun get(id: UByte): Int
    fun getColors(): Array<Color>
    fun getAsArgb(): IntArray
    fun getAsRgba(): IntArray

    /**
     * Creates a copy of the color table with an updated color at the specified identifier.
     *
     * @param id color identifier
     * @param color color value in ARGB format
     * @return a new CellStateColorTable instance with the updated color
     */
    fun copy(id: UByte, color: Int): CellStateColorTable
}