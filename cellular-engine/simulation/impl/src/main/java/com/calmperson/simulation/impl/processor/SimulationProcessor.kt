package com.calmperson.simulation.impl.processor

import com.calmperson.simulation.api.rule.Rule
import com.calmperson.simulation.impl.spatial_grid.MutableSpatialGrid
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.spatial_grid.input_buffer.SpatialGridInputBuffer
import com.calmperson.simulation.api.statistic_broadcast.SimulationStatisticBroadcast
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.Job

internal interface SimulationProcessor {
    suspend fun <T : MutableSpatialGrid> start(
        id: Long,
        spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
        statisticBroadcast: SimulationStatisticBroadcast,
        rule: Rule,
        tileSize: Int
    )

    fun <T : MutableSpatialGrid> applyInputBuffer(
        id: Long,
        spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
        inputBuffer: SpatialGridInputBuffer,
        tileSize: Int
    ): Job

    fun <T : MutableSpatialGrid> updateCellStateCount(
        id: Long,
        spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
        statisticBroadcast: SimulationStatisticBroadcast
    ): Job
    suspend fun isRunning(id: Long): Boolean
    suspend fun stop(id: Long)
    suspend fun scaleDelay(scaleFactor: Float)
    suspend fun dispose()
}