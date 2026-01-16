package com.calmperson.api.core.simulation

import com.calmperson.api.core.cell_state.CellStateRegistry
import com.calmperson.rule.api.Rule
import com.calmperson.spatial_grid.api.grid.SpatialGrid
import com.calmperson.triple_buffer.TripleBuffer
import java.util.UUID

public interface Simulation {
    public val id: UUID

    public val spatialGridTripleBuffer: TripleBuffer<SpatialGrid>
    public val inputBufferTripleBuffer: TripleBuffer<SimulationInputBufferChunksProvider>
    public val cellStateRegistry: CellStateRegistry
    public val rule: Rule

    public fun scaleUpdateRate(scaleFactor: Int)
    public fun collectStatistics(update: (Int, Int, Float, IntArray) -> Unit): UUID
    public fun isRunning(): Boolean
    public fun putCells(centerX: Int, centerY: Int, cellState: Byte, radius: Int): Boolean
    public fun releaseInputBuffer()
    public fun dispose()
}