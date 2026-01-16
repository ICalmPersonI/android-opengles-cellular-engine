package com.calmperson.spatial_grid.api.grid

import com.calmperson.triple_buffer.TripleBuffer


interface SpatialGridTripleBufferFactory {
    fun create(
        widthInChunks: Int, heightInChunks: Int,
        initialContent: InitialContent
    ): TripleBuffer<SpatialGrid>
}