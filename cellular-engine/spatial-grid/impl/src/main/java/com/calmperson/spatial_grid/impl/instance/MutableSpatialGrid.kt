package com.calmperson.spatial_grid.impl.instance

import com.calmperson.spatial_grid.api.SpatialGrid

internal interface MutableSpatialGrid : SpatialGrid {
    suspend fun put(xOffset: Int, yOffset: Int, buffer: ByteArray)
}