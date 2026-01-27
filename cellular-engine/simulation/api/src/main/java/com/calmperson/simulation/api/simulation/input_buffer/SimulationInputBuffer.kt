package com.calmperson.simulation.api.simulation.input_buffer

import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.tile.TileSize

interface SimulationInputBuffer {
    val tileSize: TileSize
    fun isEmpty(): Boolean
    fun getTile(tileX: Int, tileY: Int): ByteArray?
    suspend fun apply(spatialGrid: SpatialGrid)
    fun copy(): SimulationInputBuffer
}

