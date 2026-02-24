package com.calmperson.spatial_grid.api.tile

import kotlin.math.ceil
import kotlin.math.ln

class TileSize {

    val size: Int
    val log2: Int
    val flatSize: Int
    val flatLog2: Int

    constructor(size: Int) {
        if (size < 0 || (size and (size - 1)) != 0) {
            throw IllegalArgumentException("Tile size must be a power of two.")
        }

        this.size = size
        this.log2 = (ln(size.toDouble()) / ln(2.0)).toInt()
        this.flatSize = size * size
        this.flatLog2 = log2 * log2
    }

    fun sizeInTiles(size: Int): Int {
        return ceil(size / this.size.toDouble()).toInt()
    }

    fun sizeInUnits(size: Int): Int {
        return size shl log2
    }

}