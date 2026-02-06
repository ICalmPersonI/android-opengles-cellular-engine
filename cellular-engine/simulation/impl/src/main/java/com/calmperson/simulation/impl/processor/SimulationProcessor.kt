package com.calmperson.simulation.impl.processor

import com.calmperson.simulation.api.rule.Rule
import com.calmperson.simulation.impl.spatial_grid.MutableSpatialGrid
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.spatial_grid.input_buffer.SpatialGridInputBuffer
import com.calmperson.simulation.api.statistic_broadcast.SimulationStatisticBroadcast
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.Job
import java.util.UUID

public interface SimulationProcessor {
    public suspend fun <T : MutableSpatialGrid> start(
        id: UUID,
        spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
        statisticBroadcast: SimulationStatisticBroadcast,
        rule: Rule,
        tileSize: Int
    )

    public fun <T : MutableSpatialGrid> applyInputBuffer(
        id: UUID,
        spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
        inputBuffer: SpatialGridInputBuffer,
        tileSize: Int
    ): Job

    public fun <T : MutableSpatialGrid> updateCellStateCount(
        id: UUID,
        spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
        statisticBroadcast: SimulationStatisticBroadcast
    ): Job
    public suspend fun isRunning(id: UUID): Boolean
    public suspend fun stop(id: UUID)
    public suspend fun scaleDelay(scaleFactor: Float)
    public fun dispose()
}