package com.calmperson.simulation_runtime_controller.api

import com.calmperson.simulation_runtime_controller.api.statistics.SimulationStatisticsData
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
    suspend fun setColorScheme(ruleId: Uuid)
    fun isGridEmpty(): Boolean
    suspend fun putCells(x: Int, y: Int, cellState: UByte, radius: Int)
    suspend fun reset(ruleId: Uuid)
    suspend fun applyInputBuffer()
}