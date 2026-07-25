package com.calmperson.spatial_grid.impl.cell_state_color_table

import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.color.Color.Companion.argbToColor
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable.Companion.EMPTY_CELL_COLOR_ID
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable.Companion.STATES_NUMBER

internal class CellStateColorTableImpl : CellStateColorTable {

    private val table: Array<Color>

    /**
     * Initializes the color table with generated colors for each cell state.
     *
     * Remaining colors are calculated using a blue-based gradient with reduced
     * saturation to provide a smooth visual transition between states.
     */
    constructor() {
        this.table = Array<Color>(STATES_NUMBER) { Color.BLACK }
        table[0] = Color.BLACK
        table[EMPTY_CELL_COLOR_ID.toInt()] = Color.TRANSPARENT

        for (i in 1 until STATES_NUMBER - 1) {
            val t: Float = i.toFloat() / (STATES_NUMBER - 1)
            var r = 0f
            var g = 0.4f + t * 0.6f
            var b = 1.0f - t * 0.4f

            val desaturation = 0.5f
            r = r * (1 - desaturation) + 0.5f * desaturation
            g = g * (1 - desaturation) + 0.5f * desaturation
            b = b * (1 - desaturation) + 0.5f * desaturation
            val a = 1f

            this.table[i] = Color(r, g, b, a)
        }
    }

    /**
     * Creates a color table from an array of ARGB colors.
     *
     * @param colors array of colors in ARGB format
     */
    constructor(colors: IntArray) {
        if (colors.size != STATES_NUMBER) throw IllegalStateException()

        this.table = Array<Color>(STATES_NUMBER) { Color.BLACK }
        table[EMPTY_CELL_COLOR_ID.toInt()] = Color.TRANSPARENT

        for (i in 0 until STATES_NUMBER - 1) {
            table[i] = argbToColor(colors[i])
        }
    }

    /**
     * Creates a color table from the start and end colors.
     *
     * @param start start color in ARGB format
     * @param end end color in ARGB format
     */
    constructor(start: Int, end: Int) {
        this.table = Array<Color>(STATES_NUMBER) { Color.BLACK }
        table[0] = Color.BLACK
        table[EMPTY_CELL_COLOR_ID.toInt()] = Color.TRANSPARENT

        for (i in 1 until STATES_NUMBER - 1) {
            this.table[i] = lerpColor(
                c1 = argbToColor(start),
                c2 = argbToColor(end),
                t =  i.toFloat() / (STATES_NUMBER - 1)
            )
        }
    }

    private val rawColorsArr: IntArray = IntArray(STATES_NUMBER)

    override fun getAsArgb(): IntArray {
        for (i in 0 until STATES_NUMBER) {
            rawColorsArr[i] = table[i].argb()
        }
        return rawColorsArr
    }

    override fun getAsRgba(): IntArray {
        for (i in 0 until STATES_NUMBER) {
            rawColorsArr[i] = table[i].rgba()
        }
        return rawColorsArr
    }

    override fun get(id: UByte): Int = table[id.toInt()].argb()

    override fun getColors(): Array<Color> {
        return table
    }

    override fun copy(id: UByte, color: Int): CellStateColorTable {
        return CellStateColorTableImpl(getAsArgb()).apply {
            this.table[id.toInt()] = argbToColor(color)
        }
    }

    private fun lerpColor(c1: Color, c2: Color, t: Float): Color {
        val clampedT = t.coerceIn(0f, 1f)

        return Color(
            r = c1.r + (c2.r - c1.r) * clampedT,
            g = c1.g + (c2.g - c1.g) * clampedT,
            b = c1.b + (c2.b - c1.b) * clampedT,
            a = c1.a + (c2.a - c1.a) * clampedT
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as CellStateColorTableImpl

        return table.contentEquals(other.table)
    }

    override fun hashCode(): Int {
        return table.contentHashCode()
    }

}