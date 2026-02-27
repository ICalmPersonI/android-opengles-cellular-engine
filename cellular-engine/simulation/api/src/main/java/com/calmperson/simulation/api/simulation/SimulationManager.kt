package com.calmperson.simulation.api.simulation

import com.calmperson.layout.api.SimulationBoundsManager
import com.calmperson.simulation.api.simulation.rule.Rule
import com.calmperson.spatial_grid.api.InitialContent
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.tile.TileSize
import java.io.File

interface SimulationManager : SimulationProvider {

    val spatialGridManager: SpatialGridManager
    val simulationBoundsManager: SimulationBoundsManager

    suspend fun create(
        x: Int, y: Int,
        width: Int, height: Int,
        tileSize: TileSize,
        rule: Rule, initialContent: InitialContent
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

    suspend fun save(id: Long, dir: File)
    suspend fun load(id: Long, dir: File)
    suspend fun saveAll(dir: File)
    suspend fun dispose()
}