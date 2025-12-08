package com.calmperson.api.simulation

import com.calmperson.api.cellstate.CellStateRegistry
import com.calmperson.api.SpatialGridChunksProvider
import com.calmperson.api.TripleBuffer
import com.calmperson.api.cellstate.CellStateTransitionTable
import java.util.UUID

public interface Simulation {
    public val id: UUID

    public val spatialGridTripleBuffer: TripleBuffer<SpatialGridChunksProvider>
    public val inputBufferTripleBuffer: TripleBuffer<SimulationInputBufferChunksProvider>
    public val cellStateRegistry: CellStateRegistry
    public val cellStateTransitionTable: CellStateTransitionTable

    public fun start()
    public fun stop()
    public fun scaleUpdateRate(scaleFactor: Int)
    public fun collectStatistics(update: (Int, Int, Float, IntArray) -> Unit): UUID
    public fun isRunning(): Boolean
    public fun putCells(centerX: Int, centerY: Int, cellState: Byte, radius: Int): Boolean
    public fun releaseInputBuffer()
    public fun dispose()
}