package com.calmperson.spatial_grid.impl.input_buffer

import com.calmperson.spatial_grid.api.SpatialGridInputBuffer

internal interface MutableSpatialGridInputBuffer : SpatialGridInputBuffer {
    fun put(x: Int, y: Int, value: UByte)
    fun clear()
}