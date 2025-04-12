package com.calmperson.cellularfieldengine

data class CellState(
    private val x: Int,
    private val y: Int,
    private val color: FloatArray = floatArrayOf(0f, 0f, 0f, 0f)
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as CellState

        if (x != other.x) return false
        if (y != other.y) return false
        if (!color.contentEquals(other.color)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = x
        result = 31 * result + y
        result = 31 * result + color.contentHashCode()
        return result
    }
}