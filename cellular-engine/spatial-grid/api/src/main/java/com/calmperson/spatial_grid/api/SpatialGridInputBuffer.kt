package com.calmperson.spatial_grid.api

import com.calmperson.spatial_grid.api.tile.TileSize

interface SpatialGridInputBuffer {
    val tileSize: TileSize

    fun isEmpty(): Boolean
    fun getTile(tileX: Int, tileY: Int): ByteArray?
    suspend fun apply(spatialGrid: SpatialGrid)
    fun copy(): SpatialGridInputBuffer
}