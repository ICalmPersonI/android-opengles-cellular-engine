package com.calmperson.simulation.api.simulation

import com.calmperson.simulation.api.spatial_grid.InitialContent
import com.calmperson.simulation.api.rule.Rule
import com.calmperson.simulation.api.tile.TileSize
import java.io.File
import java.util.UUID

public interface SimulationManager : SimulationProvider {
    public fun create(
        tileSize: TileSize,
        widthInTiles: Int, heightInTiles: Int,
        totalWidth: Int, totalHeight: Int,
        rule: Rule, initialContent: InitialContent,
        inputBufferCapacity: Int
    ): UUID
    public suspend fun start(id: UUID, tileSize: TileSize)
    public suspend fun isRunning(id: UUID): Boolean
    public suspend fun stop(id: UUID)
    public fun updateCellStateCount(id: UUID)
    public fun releaseInputBuffers()
    public fun remove(id: UUID)
    public fun putCells(
        simId: UUID, centerX: Int, centerY: Int,
        cellState: Byte, radius: Int
    ): Boolean
    public suspend fun save(dir: File)
    public suspend fun load(dir: Array<File>)
    public fun dispose()
}