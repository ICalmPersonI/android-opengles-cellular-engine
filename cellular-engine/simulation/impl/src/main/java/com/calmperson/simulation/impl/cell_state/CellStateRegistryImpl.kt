package com.calmperson.simulation.impl.cell_state

import com.calmperson.api.gl.color.Color
import com.calmperson.simulation.api.cell_state.CellStateRegistry
import kotlin.concurrent.Volatile

internal class CellStateRegistryImpl : CellStateRegistry {

    companion object {
        const val EMPTY_CELL_STATE_ID: Int = 255
        const val CELL_STATES_NUMBER: Int = 256
    }

    @Volatile
    private var colors = Array<Color>(CELL_STATES_NUMBER) { Color.BLACK }

    init {
        colors[EMPTY_CELL_STATE_ID] = Color.TRANSPARENT
    }

    override fun edit(stateId: Int, color: Color) {
        if (stateId == EMPTY_CELL_STATE_ID) return

        val clone = Array<Color>(CELL_STATES_NUMBER) { i -> colors[i].cpy() }

        clone[stateId] = color
        colors = clone
    }

    override fun fillWithRandomColors() {
        for (i in 0 until CELL_STATES_NUMBER - 1) {
            val t: Float = i.toFloat() / (CELL_STATES_NUMBER - 1)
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

    private val rawColorsArr: IntArray = IntArray(CELL_STATES_NUMBER)

    override fun getRawColors(): IntArray {
        for (i in 0 until CELL_STATES_NUMBER) {
            rawColorsArr[i] = colors[i].toIntBits()
        }
        return rawColorsArr
    }

    override fun getColors(): Array<Color> {
        return colors
    }
}