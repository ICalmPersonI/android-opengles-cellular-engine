package com.calmperson.spatial_grid.api

import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable
import com.calmperson.api.gl.thread_safe_double_buffer.ThreadSafeDoubleBufferView

interface SpatialGridInstance {
    val id: Long
    val spatialGridDoubleBufferView: ThreadSafeDoubleBufferView<SpatialGrid>
    val inputDoubleBufferView: ThreadSafeDoubleBufferView<SpatialGridInputBuffer>
    val cellStateColorTable: CellStateColorTable

    suspend fun release()
}