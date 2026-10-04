package com.calmperson.spatial_grid.api.tile

import kotlin.math.ln

class TileArray {

    val tileSize: Int
    val tileCount: Int
    val log2: Int
    val flatSize: Int
    val flatLog2: Int

    constructor(size: Int, count: Int) {
        if (size < 0 || (size and (size - 1)) != 0) {
            throw IllegalArgumentException("Tile size must be a power of two.")
        }

        this.tileSize = size
        this.tileCount = count
        this.log2 = (ln(size.toDouble()) / ln(2.0)).toInt()
        this.flatSize = size * size
        this.flatLog2 = log2 * log2
    }

    val length: Int
        get() = tileCount shl log2

}