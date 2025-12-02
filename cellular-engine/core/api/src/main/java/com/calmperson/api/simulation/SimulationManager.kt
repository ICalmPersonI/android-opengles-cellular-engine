package com.calmperson.api.simulation

import com.calmperson.api.CellStateTransitionTable
import kotlinx.coroutines.CoroutineScope

public interface SimulationManager : SimulationProvider {
    public fun create(
        centerWorldX: Int, centerWorldY: Int,
        width: Int, height: Int,
        transitionTable: CellStateTransitionTable,
        scope: CoroutineScope,
    )
    public fun move(id: Short, worldX: Int, worldY: Int)
    public fun putCells(centerX: Int, centerY: Int, cellState: Byte, radius: Int): Boolean
    public fun releaseInputBuffers()
    public fun dispose()
}