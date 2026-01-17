package com.calmperson.spatial_grid.api.grid

import com.calmperson.triple_buffer.TripleBuffer


interface SpatialGridTripleBufferFactory {
    fun create(
        width: Int, height: Int,
        initialContent: InitialContent
    ): TripleBuffer<SpatialGrid>
}