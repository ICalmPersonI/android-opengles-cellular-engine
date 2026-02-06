package com.calmperson.simulation.api.simulation

import com.calmperson.simulation.api.cell_state.CellStateRegistry
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.rule.Rule
import com.calmperson.simulation.api.spatial_grid.input_buffer.SpatialGridInputBuffer
import com.calmperson.simulation.api.statistic_broadcast.SimulationStatisticBroadcast
import com.calmperson.triple_buffer.TripleBuffer
import java.util.UUID

public interface Simulation {
    public val id: UUID

    public val spatialGridTripleBuffer: TripleBuffer<SpatialGrid>
    public val spatialGridInputTripleBuffer: TripleBuffer<SpatialGridInputBuffer>
    public val cellStateRegistry: CellStateRegistry
    public val statisticBroadcast: SimulationStatisticBroadcast
    public val rule: Rule

    public fun putCells(centerX: Int, centerY: Int, cellState: Byte, radius: Int): Boolean
    public fun dispose()
}