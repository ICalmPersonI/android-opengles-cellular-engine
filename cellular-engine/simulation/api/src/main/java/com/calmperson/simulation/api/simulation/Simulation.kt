package com.calmperson.simulation.api.simulation

import com.calmperson.simulation.api.cell_state.CellStateRegistry
import com.calmperson.simulation.api.grid.SpatialGrid
import com.calmperson.simulation.api.rule.Rule
import com.calmperson.triple_buffer.TripleBuffer
import java.util.UUID

public interface Simulation {
    public val id: UUID

    public val spatialGridTripleBuffer: TripleBuffer<SpatialGrid>
    //public val inputBufferTripleBuffer: TripleBuffer<SimulationInputBufferChunksProvider>
    public val cellStateRegistry: CellStateRegistry
    public val rule: Rule

    public fun scaleUpdateRate(scaleFactor: Int)
    public fun collectStatistics(update: (Int, Int, Float, IntArray) -> Unit): UUID
    public fun isRunning(): Boolean
    public fun putCells(centerX: Int, centerY: Int, cellState: Byte, radius: Int): Boolean
    public fun releaseInputBuffer()
    public fun dispose()
}