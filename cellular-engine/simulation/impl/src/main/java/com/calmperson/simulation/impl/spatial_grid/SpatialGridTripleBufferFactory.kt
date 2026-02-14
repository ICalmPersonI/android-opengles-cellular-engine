package com.calmperson.simulation.impl.spatial_grid

import com.calmperson.simulation.api.spatial_grid.InitialContent
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.tile.TileSize
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer

internal interface SpatialGridTripleBufferFactory<T : MutableSpatialGrid> {
    suspend fun create(
        width: Int, height: Int,
        tileSize: TileSize,
        initialContent: InitialContent
    ): ThreadSafeTripleBuffer<SpatialGrid, T>
}