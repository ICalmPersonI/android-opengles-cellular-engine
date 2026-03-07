package com.calmperson.spatial_grid.api

import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable
import com.calmperson.triple_buffer.TripleBuffer

interface SpatialGridInstance {
    val id: Long
    val tripleBuffer: TripleBuffer<SpatialGrid>
    val inputTripleBuffer: TripleBuffer<SpatialGridInputBuffer>
    val cellStateColorTable: CellStateColorTable

    suspend fun release()
}