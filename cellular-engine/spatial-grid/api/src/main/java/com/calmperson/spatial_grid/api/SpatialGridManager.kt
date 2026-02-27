package com.calmperson.spatial_grid.api

import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.uint8_buffer.api.Uint8Buffer
import kotlinx.coroutines.CompletableDeferred
import java.io.File

interface SpatialGridManager : SpatialGridInstanceProvider {

    suspend fun create(
        id: Long,
        tileSize: TileSize, widthInTiles: Int, heightInTiles: Int,
        initialContent: InitialContent
    ): SpatialGridInstance
    suspend fun remove(id: Long)
    suspend fun startRepeatableComputeTask(id: Long, fragmentShader: String, tileSize: TileSize,  afterEnd: (Long) -> Unit)
    suspend fun stopRepeatableTask(id: Long)
    suspend fun isRepeatableTaskActive(id: Long): Boolean
    suspend fun <T> requestUint8Buffer(id: Long, result: suspend (Uint8Buffer) -> T): CompletableDeferred<T>?
    suspend fun applyInputBuffer(id: Long)
    suspend fun scaleSpatialGridProcessorDelay(scaleFactor: Float)
    suspend fun putCells(
        id: Long, centerX: Int, centerY: Int,
        cellState: Byte, radius: Int
    ): Boolean

    suspend fun load(id: Long, dir: File)
    suspend fun save(id: Long, dir: File)
    suspend fun dispose()



}