package com.calmperson.simulation.api.simulation

import com.calmperson.simulation.api.cell_state.CellStateRegistry
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.rule.Rule
import com.calmperson.simulation.api.simulation.input_buffer.SimulationInputBuffer
import com.calmperson.triple_buffer.TripleBuffer
import java.util.UUID

public interface Simulation {
    public val id: UUID

    public val spatialGridTripleBuffer: TripleBuffer<SpatialGrid>
    public val inputTripleBuffer: TripleBuffer<SimulationInputBuffer>
    public val cellStateRegistry: CellStateRegistry
    public val rule: Rule

    public fun putCells(centerX: Int, centerY: Int, cellState: Byte, radius: Int): Boolean
    public fun dispose()
}