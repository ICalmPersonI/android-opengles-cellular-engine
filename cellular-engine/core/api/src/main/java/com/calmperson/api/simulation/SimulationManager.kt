package com.calmperson.api.simulation

import com.calmperson.api.CellStateTransitionTable
import kotlinx.coroutines.CoroutineScope

public interface SimulationManager : SimulationProvider {
    public fun create(
        width: Int, height: Int,
        transitionTable: CellStateTransitionTable,
        scope: CoroutineScope,
    ): Short
    public fun putCells(
        bounds: SimulationBounds, centerX: Int, centerY: Int,
        cellState: Byte, radius: Int
    ): Boolean
    public fun releaseInputBuffers()
    public fun dispose()
}