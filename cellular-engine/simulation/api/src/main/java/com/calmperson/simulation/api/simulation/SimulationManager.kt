package com.calmperson.simulation.api.simulation

import com.calmperson.simulation.api.spatial_grid.InitialContent
import com.calmperson.simulation.api.rule.Rule
import com.calmperson.simulation.api.tile.TileSize
import java.io.File

interface SimulationManager : SimulationProvider {
    suspend fun create(
        tileSize: TileSize,
        widthInTiles: Int, heightInTiles: Int,
        totalWidth: Int, totalHeight: Int,
        rule: Rule, initialContent: InitialContent,
        inputBufferCapacity: Int
    ): Long
    suspend fun start(id: Long, tileSize: TileSize)
    suspend fun isRunning(id: Long): Boolean
    suspend fun stop(id: Long)
    suspend fun updateCellStateCount(id: Long)
    suspend fun releaseInputBuffers()
    suspend fun remove(id: Long)
    suspend fun putCells(
        simId: Long, centerX: Int, centerY: Int,
        cellState: Byte, radius: Int
    ): Boolean
    suspend fun save(dir: File)
    suspend fun load(dir: Array<File>)
    suspend fun dispose()
}