package com.calmperson.cellular_engine.rule.api.cell_state_color_table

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
     * @param id color identifier (0-255)
     */
    fun get(id: UByte): Color
    fun getColors(): List<Color>
    fun getAsArgb(): List<Int>
    fun getAsRgba(): List<Int>

    /**
     * Creates a copy of the color table with an updated color at the specified identifier.
     *
     * @param id color identifier (0-255)
     * @return a new CellStateColorTable instance with the updated color
     */
    fun set(id: UByte, color: Color): CellStateColorTable
    fun copy(): CellStateColorTable
}