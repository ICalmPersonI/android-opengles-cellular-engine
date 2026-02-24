package com.calmperson.spatial_grid.impl.processor

import com.calmperson.rule.api.Rule
import com.calmperson.simulation.statistics_broadcast.api.SimulationStatisticsBroadcast
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.spatial_grid.impl.instance.SpatialGridInstanceImpl
import com.calmperson.uint8_buffer.api.Uint8Buffer
import kotlinx.coroutines.CompletableDeferred

internal interface SpatialGridProcessor {

    suspend fun computeRule(
        instance: SpatialGridInstanceImpl,
        statisticBroadcast: SimulationStatisticsBroadcast,
        rule: Rule,
        tileSize: TileSize
    )
    suspend fun stopComputingRule(instance: SpatialGridInstanceImpl)
    suspend fun isRuleComputing(instance: SpatialGridInstanceImpl): Boolean
    suspend fun applyInputBuffer(instance: SpatialGridInstanceImpl, tileSize: TileSize)
    suspend fun applyUint8Buffer(instance: SpatialGridInstanceImpl, buffer: Uint8Buffer)
    suspend fun applyByteBuffer(instance: SpatialGridInstanceImpl, byteArray: ByteArray)
    suspend fun requestUint8Buffer(instance: SpatialGridInstanceImpl, result: suspend (Uint8Buffer) -> Result<Unit>): CompletableDeferred<Result<Unit>>
    suspend fun scaleDelay(scaleFactor: Float)
    suspend fun dispose()

}