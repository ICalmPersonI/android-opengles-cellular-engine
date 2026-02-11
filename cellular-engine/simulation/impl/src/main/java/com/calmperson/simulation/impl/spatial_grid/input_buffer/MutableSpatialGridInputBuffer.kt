package com.calmperson.simulation.impl.spatial_grid.input_buffer

import com.calmperson.simulation.api.spatial_grid.input_buffer.SpatialGridInputBuffer

internal interface MutableSpatialGridInputBuffer : SpatialGridInputBuffer {
    fun put(x: Int, y: Int, value: Byte)
    fun clear()
}