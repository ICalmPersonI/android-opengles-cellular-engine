package com.calmperson.simulation.impl.spatial_grid

import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import java.nio.ByteBuffer

interface MutableSpatialGrid : SpatialGrid {
    suspend fun put(xOffset: Int, yOffset: Int, width: Int, height: Int, buffer: ByteBuffer)
    suspend fun put(x: Int, y: Int, value: Byte)
}