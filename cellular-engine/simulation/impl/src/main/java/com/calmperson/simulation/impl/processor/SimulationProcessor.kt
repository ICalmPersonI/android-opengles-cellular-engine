package com.calmperson.simulation.impl.processor

import com.calmperson.api.gl.texture.TextureReadBuffer
import com.calmperson.simulation.api.rule.Rule
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.spatial_grid.input_buffer.SpatialGridInputBuffer
import com.calmperson.simulation.api.statistic_broadcast.SimulationStatisticBroadcast
import com.calmperson.simulation.api.tile.TileSize
import com.calmperson.simulation.impl.spatial_grid.MutableSpatialGrid
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer

internal interface SimulationProcessor {

    suspend fun <T : MutableSpatialGrid> computeRule(
        simulationId: Long,
        spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
        statisticBroadcast: SimulationStatisticBroadcast,
        rule: Rule,
        tileSize: TileSize
    )
    suspend fun stopComputingRule(simulationId: Long)
    suspend fun isRuleComputing(simulationId: Long): Boolean
    suspend fun <T : MutableSpatialGrid> applyInputBuffer(
        simulationId: Long,
        spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
        inputBuffer: SpatialGridInputBuffer,
        tileSize: TileSize
    )
    suspend fun <T : MutableSpatialGrid> updateCellStateCount(
        simulationId: Long,
        spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
        spatialGridReadBuffer: TextureReadBuffer,
        statisticBroadcast: SimulationStatisticBroadcast
    )

    suspend fun dispose()
}