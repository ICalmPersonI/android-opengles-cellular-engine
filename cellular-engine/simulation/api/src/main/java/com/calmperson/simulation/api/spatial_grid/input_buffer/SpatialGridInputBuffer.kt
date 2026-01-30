package com.calmperson.simulation.api.spatial_grid.input_buffer

import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.tile.TileSize

interface SpatialGridInputBuffer {
    val tileSize: TileSize
    fun isEmpty(): Boolean
    fun getTile(tileX: Int, tileY: Int): ByteArray?
    suspend fun apply(spatialGrid: SpatialGrid)
    fun copy(): SpatialGridInputBuffer
}

