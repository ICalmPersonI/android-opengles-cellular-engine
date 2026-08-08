package com.calmperson.spatial_grid.api

import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable
import com.calmperson.api.gl.thread_safe_double_buffer.ThreadSafeDoubleBufferView
import com.calmperson.api.gl.thread_safe_triple_buffer.ThreadSafeTripleBufferView

interface SpatialGridInstance {
    val id: Long
    val spatialGridTripleBufferView: ThreadSafeTripleBufferView<SpatialGrid>
    val inputDoubleBufferView: ThreadSafeDoubleBufferView<SpatialGridInputBuffer>
    val cellStateColorTable: CellStateColorTable

    suspend fun release()
}