package com.calmperson.api.simulation

import com.calmperson.api.scene.SimulationBounds
import com.calmperson.rule.api.Rule
import kotlinx.coroutines.CoroutineScope
import java.io.File
import java.util.UUID

public interface SimulationManager : SimulationProvider {
    public fun create(
        width: Int, height: Int,
        rule: Rule,
        scope: CoroutineScope,
    ): UUID
    public fun remove(id: UUID)
    public fun putCells(
        bounds: SimulationBounds, centerX: Int, centerY: Int,
        cellState: Byte, radius: Int
    ): Boolean
    public fun releaseInputBuffers()
    public suspend fun save(dir: File)
    public suspend fun load(dir: Array<File>)
    public fun dispose()
}