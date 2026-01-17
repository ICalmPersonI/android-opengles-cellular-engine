package com.calmperson.api.core.simulation

import com.calmperson.api.core.scene.SimulationBounds
import com.calmperson.rule.api.Rule
import java.io.File
import java.util.UUID

public interface SimulationManager : SimulationProvider {
    public fun create(width: Int, height: Int, rule: Rule): UUID
    public suspend fun start(id: UUID)
    public suspend fun isRunning(id: UUID): Boolean
    public suspend fun stop(id: UUID)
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