package com.calmperson.simulation.api.simulation.input_buffer

import com.calmperson.simulation.api.spatial_grid.SpatialGrid

interface SimulationInputBuffer {
    fun isEmpty(): Boolean
    fun getTile(tileX: Int, tileY: Int): ByteArray?
    suspend fun apply(spatialGrid: SpatialGrid)
    fun copy(): SimulationInputBuffer
}

