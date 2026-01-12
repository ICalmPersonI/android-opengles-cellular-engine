package com.calmperson.api.core.simulation

import com.calmperson.api.core.cell_state.CellStateRegistry
import com.calmperson.api.core.TripleBuffer
import com.calmperson.api.core.spatial_grid.SpatialGrid
import java.util.UUID

public interface Simulation {
    public val id: UUID

    public val spatialGridTripleBuffer: TripleBuffer<SpatialGrid>
    public val inputBufferTripleBuffer: TripleBuffer<SimulationInputBufferChunksProvider>
    public val cellStateRegistry: CellStateRegistry

    public fun start()
    public fun stop()
    public fun scaleUpdateRate(scaleFactor: Int)
    public fun collectStatistics(update: (Int, Int, Float, IntArray) -> Unit): UUID
    public fun isRunning(): Boolean
    public fun putCells(centerX: Int, centerY: Int, cellState: Byte, radius: Int): Boolean
    public fun releaseInputBuffer()
    public fun dispose()
}