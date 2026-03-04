package com.calmperson.spatial_grid.api

import com.calmperson.api.gl.off_render_processor.metric.OffRenderProcessorMetricBroadcast
import com.calmperson.initial_content.InitialContent
import com.calmperson.spatial_grid.api.tile.TileSize
import kotlinx.coroutines.CompletableDeferred
import java.io.File

interface SpatialGridManager : SpatialGridInstanceProvider {

    val processorMetricBroadcast: OffRenderProcessorMetricBroadcast

    suspend fun create(
        id: Long,
        tileSize: TileSize, widthInTiles: Int, heightInTiles: Int,
        initialContent: InitialContent
    ): SpatialGridInstance
    suspend fun remove(id: Long)
    suspend fun startRepeatableComputeTask(id: Long, fragmentShader: String, tileSize: TileSize,  afterEnd: (Long) -> Unit)
    suspend fun stopRepeatableTask(id: Long)
    suspend fun isRepeatableTaskActive(id: Long): Boolean
    suspend fun requestByteArray(id: Long, result: suspend (ByteArray) -> ByteArray): CompletableDeferred<ByteArray>?
    suspend fun applyInputBuffer(id: Long)
    suspend fun scaleSpatialGridProcessorDelay(scaleFactor: Float)
    suspend fun putCells(
        id: Long, centerX: Int, centerY: Int,
        cellStateId: UByte, radius: Int
    ): Boolean

    suspend fun load(id: Long, dir: File)
    suspend fun save(id: Long, dir: File)
    suspend fun dispose()



}