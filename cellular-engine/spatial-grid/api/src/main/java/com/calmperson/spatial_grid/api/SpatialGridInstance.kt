package com.calmperson.spatial_grid.api

import com.calmperson.spatial_grid.api.cell_color_registry.CellColorRegistry
import com.calmperson.triple_buffer.TripleBuffer

interface SpatialGridInstance {
    val id: Long
    val tripleBuffer: TripleBuffer<SpatialGrid>
    val inputTripleBuffer: TripleBuffer<SpatialGridInputBuffer>
    val cellColorRegistry: CellColorRegistry

    suspend fun dispose()
}