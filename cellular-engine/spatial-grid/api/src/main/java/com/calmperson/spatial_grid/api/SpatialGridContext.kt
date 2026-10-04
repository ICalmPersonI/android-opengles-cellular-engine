package com.calmperson.spatial_grid.api

import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.thread_safe_double_buffer.ThreadSafeDoubleBufferView
import com.calmperson.api.gl.thread_safe_triple_buffer.ThreadSafeTripleBufferView
import com.calmperson.spatial_grid.api.tile.TileArray

interface SpatialGridContext {

    val size: TileArray
    val bounds: SpatialGridBounds

    val spatialGridTripleBufferView: ThreadSafeTripleBufferView<SpatialGrid>
    val inputDoubleBufferView: ThreadSafeDoubleBufferView<SpatialGridInputBuffer>
    val colors: List<Color>

    suspend fun release()
}