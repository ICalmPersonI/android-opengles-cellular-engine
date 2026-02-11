package com.calmperson.simulation.impl.spatial_grid

import com.calmperson.simulation.api.spatial_grid.SpatialGrid

internal interface MutableSpatialGrid : SpatialGrid {
    suspend fun put(xOffset: Int, yOffset: Int, buffer: ByteArray)
}