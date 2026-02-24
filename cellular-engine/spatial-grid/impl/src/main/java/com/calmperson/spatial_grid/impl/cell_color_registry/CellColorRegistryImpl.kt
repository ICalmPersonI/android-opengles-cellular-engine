package com.calmperson.spatial_grid.impl.cell_color_registry

import com.calmperson.api.gl.color.Color
import com.calmperson.spatial_grid.api.cell_color_registry.CellColorRegistry
import com.calmperson.spatial_grid.api.cell_color_registry.CellColorRegistry.Companion.CELL_COLORS_NUMBER
import com.calmperson.spatial_grid.api.cell_color_registry.CellColorRegistry.Companion.EMPTY_CELL_COLOR_ID
import java.nio.ByteBuffer

internal class CellColorRegistryImpl constructor() : CellColorRegistry {

    @Volatile
    private var colors = Array(CELL_COLORS_NUMBER) { Color.BLACK }

    init {
        colors[EMPTY_CELL_COLOR_ID] = Color.TRANSPARENT
    }

    constructor(bytes: ByteArray) : this() {
        val intBuffer = ByteBuffer.wrap(bytes)
        for (i in colors.indices) {
            colors[i] = Color.rgba8888ToColor(intBuffer.int)
        }
    }

    override fun edit(colorId: Int, color: Color) {
        if (colorId == EMPTY_CELL_COLOR_ID) return

        val clone = Array(CELL_COLORS_NUMBER) { i -> colors[i].cpy() }

        clone[colorId] = color
        colors = clone
    }

    override fun fillWithRandomColors() {
        for (i in 0 until CELL_COLORS_NUMBER - 1) {
            val t: Float = i.toFloat() / (CELL_COLORS_NUMBER - 1)
            var r = 0f
            var g = 0.4f + t * 0.6f
            var b = 1.0f - t * 0.4f

            val desaturation = 0.5f
            r = r * (1 - desaturation) + 0.5f * desaturation
            g = g * (1 - desaturation) + 0.5f * desaturation
            b = b * (1 - desaturation) + 0.5f * desaturation
            val a = 1f

            colors[i] = Color(r, g, b, a)
        }
    }

    private val rawColorsArr: IntArray = IntArray(CELL_COLORS_NUMBER)

    override fun getRawColors(): IntArray {
        for (i in 0 until CELL_COLORS_NUMBER) {
            rawColorsArr[i] = colors[i].toIntBits()
        }
        return rawColorsArr
    }

    override fun getColors(): Array<Color> {
        return colors
    }

    fun serialize(): ByteArray {
        val byteBuffer = ByteBuffer.allocate(colors.size * 4)
        colors.forEach { byteBuffer.putInt(it.toIntBits()) }
        return byteBuffer.array()
    }

}