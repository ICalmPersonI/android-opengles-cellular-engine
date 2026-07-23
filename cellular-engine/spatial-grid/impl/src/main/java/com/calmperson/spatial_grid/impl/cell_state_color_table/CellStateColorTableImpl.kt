package com.calmperson.spatial_grid.impl.cell_state_color_table

import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.color.Color.Companion.argbToColor
import com.calmperson.api.gl.color.Color.Companion.rgba8888ToColor
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable.Companion.EMPTY_CELL_COLOR_ID
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable.Companion.STATES_NUMBER
import java.nio.ByteBuffer

internal class CellStateColorTableImpl() : CellStateColorTable {


    @Volatile
    private var table = Array(STATES_NUMBER) { Color.BLACK }

    init {
        table[EMPTY_CELL_COLOR_ID.toInt()] = Color.TRANSPARENT
    }

    constructor(bytes: ByteArray) : this() {
        val intBuffer = ByteBuffer.wrap(bytes)
        for (i in table.indices) {
            table[i] = rgba8888ToColor(intBuffer.int)
        }
    }

    override fun setAsRgba(colors: IntArray) {
        if (colors.size != STATES_NUMBER) throw IllegalStateException()

        val clone = Array(STATES_NUMBER) { i -> table[i].cpy() }

        for (i in 0 until STATES_NUMBER - 1) {
            clone[i] = rgba8888ToColor(colors[i])
        }

        table = clone
    }

    override fun setAsArgb(colors: IntArray) {
        if (colors.size != STATES_NUMBER) throw IllegalStateException()

        val clone = Array(STATES_NUMBER) { i -> table[i].cpy() }

        for (i in 0 until STATES_NUMBER - 1) {
            clone[i] = argbToColor(colors[i])
        }

        table = clone
    }

    override fun edit(cellStateId: UByte, color: Color) {
        if (cellStateId == EMPTY_CELL_COLOR_ID) return

        val clone = Array(STATES_NUMBER) { i -> table[i].cpy() }

        clone[cellStateId.toInt()] = color
        table = clone
    }

    override fun fillWith(start: Color, end: Color) {
        val clone = Array(STATES_NUMBER) { i -> table[i].cpy() }

        for (i in 0 until STATES_NUMBER - 1) {
            clone[i] = lerpColor(
                c1 = start,
                c2 = end,
                t =  i.toFloat() / (STATES_NUMBER - 1)
            )
        }

        table = clone
    }

    override fun fillWithRandomColors() {
        for (i in 0 until STATES_NUMBER - 1) {
            val t: Float = i.toFloat() / (STATES_NUMBER - 1)
            var r = 0f
            var g = 0.4f + t * 0.6f
            var b = 1.0f - t * 0.4f

            val desaturation = 0.5f
            r = r * (1 - desaturation) + 0.5f * desaturation
            g = g * (1 - desaturation) + 0.5f * desaturation
            b = b * (1 - desaturation) + 0.5f * desaturation
            val a = 1f

            table[i] = Color(r, g, b, a)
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

    override fun getColors(): Array<Color> {
        return table
    }

    override fun getColor(cellStateId: UByte): Color {
        return table[cellStateId.toInt()]
    }

    fun serialize(): ByteArray {
        val byteBuffer = ByteBuffer.allocate(table.size * 4)
        table.forEach { byteBuffer.putInt(it.argb()) }
        return byteBuffer.array()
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

}