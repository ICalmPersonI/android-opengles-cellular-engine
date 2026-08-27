package com.calmperson.cellular_engine.rule.api.cell_state_color_table

import com.calmperson.api.gl.color.Color

interface CellStateColorTableFactory {

    /**
     * Initializes the color table with generated colors for each cell state.
     *
     * Remaining colors are calculated using a blue-based gradient with reduced
     * saturation to provide a smooth visual transition between states.
     */
    fun create(): CellStateColorTable

    /**
     * Creates a color table from an array of ARGB colors.
     *
     * @param colors array of colors in ARGB format
     * @param argb argb mode otherwise rgba
     */
    fun create(colors: List<Int>, argb: Boolean): CellStateColorTable

    /**
     * Creates a color table from the start and end colors.
     *
     * @param start start color in ARGB format
     * @param end end color in ARGB format
     */
    fun create(start: Color, end: Color): CellStateColorTable

}