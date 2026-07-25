package com.calmperson.spatial_grid.api.cell_state_color_table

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
     */
    fun create(colors: IntArray): CellStateColorTable

    /**
     * Creates a color table from the start and end colors.
     *
     * @param start start color in ARGB format
     * @param end end color in ARGB format
     */
    fun create(start: Int, end: Int): CellStateColorTable

}