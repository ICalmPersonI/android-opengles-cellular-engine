package com.calmperson.spatial_grid.impl.processor

import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.spatial_grid.impl.instance.SpatialGridInstanceImpl
import com.calmperson.uint8_buffer.api.Uint8Buffer
import kotlinx.coroutines.CompletableDeferred

internal interface SpatialGridProcessor {
    suspend fun startRepeatableComputeTask(
        instance: SpatialGridInstanceImpl, fragmentShader: String, tileSize: TileSize,
        afterEnd: (Long) -> Unit
    )
    suspend fun stopRepeatableTask(instance: SpatialGridInstanceImpl)
    suspend fun isRepeatableTaskActive(instance: SpatialGridInstanceImpl): Boolean
    suspend fun applyInputBuffer(instance: SpatialGridInstanceImpl, tileSize: TileSize)
    suspend fun applyUint8Buffer(instance: SpatialGridInstanceImpl, buffer: Uint8Buffer)
    suspend fun applyByteBuffer(instance: SpatialGridInstanceImpl, byteArray: ByteArray)
    suspend fun <T> requestUint8Buffer(instance: SpatialGridInstanceImpl, result: suspend (Uint8Buffer) -> T): CompletableDeferred<T>
    suspend fun scaleDelay(scaleFactor: Float)
    suspend fun dispose()

}