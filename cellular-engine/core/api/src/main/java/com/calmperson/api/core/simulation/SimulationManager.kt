package com.calmperson.api.core.simulation

import com.calmperson.api.core.scene.SimulationBounds
import com.calmperson.rule.api.Rule
import java.io.File
import java.util.UUID

public interface SimulationManager : SimulationProvider {
    public fun create(widthInChunks: Int, heightInChunks: Int, rule: Rule): UUID
    public fun start(id: UUID)
    public fun isRunning(id: UUID): Boolean
    public fun stop(id: UUID)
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