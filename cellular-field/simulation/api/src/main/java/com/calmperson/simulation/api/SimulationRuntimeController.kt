package com.calmperson.simulation.api

import com.calmperson.simulation.api.statistics.SimulationStatisticsData
import com.calmperson.spatial_grid.api.SpatialGridContent
import com.calmperson.spatial_grid.api.tile.TileArray
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface SimulationRuntimeController {

    val statistics: SharedFlow<SimulationStatisticsData>
    val isSimulationActive: StateFlow<Boolean>

    suspend fun stepForward(ruleId: Uuid)
    suspend fun start(ruleId: Uuid)
    suspend fun stop()
    suspend fun putCells(x: Int, y: Int, cellState: UByte, radius: Int)
    suspend fun fill(spatialGridContent: SpatialGridContent)
    suspend fun applyInputBuffer()
    suspend fun saveState()
    suspend fun reset()
}