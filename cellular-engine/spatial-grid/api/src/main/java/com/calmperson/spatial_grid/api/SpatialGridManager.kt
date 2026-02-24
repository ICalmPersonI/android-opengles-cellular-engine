package com.calmperson.spatial_grid.api

import com.calmperson.rule.api.Rule
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.simulation.statistics_broadcast.api.SimulationStatisticsBroadcast
import java.io.File

interface SpatialGridManager : SpatialGridInstanceProvider {

    suspend fun create(
        id: Long,
        tileSize: TileSize, widthInTiles: Int, heightInTiles: Int,
        initialContent: InitialContent
    ): SpatialGridInstance
    suspend fun remove(id: Long)
    suspend fun startRuleComputing(id: Long, rule: Rule, statisticsBroadcast: SimulationStatisticsBroadcast, tileSize: TileSize)
    suspend fun stopRuleComputing(id: Long)
    suspend fun isRuleComputing(id: Long): Boolean
    suspend fun applyInputBuffer(id: Long)
    suspend fun collectStatistic(id: Long, statisticsBroadcast: SimulationStatisticsBroadcast)
    suspend fun scaleProcessorDelay(scaleFactor: Float)
    suspend fun putCells(
        id: Long, centerX: Int, centerY: Int,
        cellState: Byte, radius: Int
    ): Boolean

    suspend fun load(id: Long, dir: File)
    suspend fun save(id: Long, dir: File)
    suspend fun dispose()



}