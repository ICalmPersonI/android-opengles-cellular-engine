package com.calmperson.spatial_grid.impl.processor.task.io.write

internal data class WriteTileData(
    val x: Int, val y: Int,
    val width: Int, val height: Int,
    val tile: ByteArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as WriteTileData

        if (x != other.x) return false
        if (y != other.y) return false
        if (height != other.height) return false
        if (width != other.width) return false
        if (!tile.contentEquals(other.tile)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = x
        result = 31 * result + y
        result = 31 * result + height
        result = 31 * result + width
        result = 31 * result + tile.contentHashCode()
        return result
    }

}