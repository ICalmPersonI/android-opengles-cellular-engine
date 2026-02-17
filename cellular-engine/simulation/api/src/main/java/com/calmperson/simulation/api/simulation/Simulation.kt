package com.calmperson.simulation.api.simulation

import com.calmperson.api.gl.texture.TextureReadBuffer
import com.calmperson.simulation.api.cell_state.CellStateRegistry
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.rule.Rule
import com.calmperson.simulation.api.spatial_grid.input_buffer.SpatialGridInputBuffer
import com.calmperson.simulation.api.statistic_broadcast.SimulationStatisticBroadcast
import com.calmperson.triple_buffer.TripleBuffer

interface Simulation {
    val id: Long

    val spatialGridTripleBuffer: TripleBuffer<SpatialGrid>
    val spatialGridInputTripleBuffer: TripleBuffer<SpatialGridInputBuffer>
    val spatialGridReadBuffer: TextureReadBuffer
    val cellStateRegistry: CellStateRegistry
    val statisticBroadcast: SimulationStatisticBroadcast
    val rule: Rule

    suspend fun putCells(centerX: Int, centerY: Int, cellState: Byte, radius: Int): Boolean
    suspend fun dispose()
}