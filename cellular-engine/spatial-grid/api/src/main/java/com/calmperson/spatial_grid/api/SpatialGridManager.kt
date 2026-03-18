package com.calmperson.spatial_grid.api

import com.calmperson.spatial_grid.api.tile.TileSize
import java.io.File
import java.util.UUID

interface SpatialGridManager : SpatialGridInstanceProvider {
    suspend fun create(
        id: Long,
        tileSize: TileSize, widthInTiles: Int, heightInTiles: Int,
        initialContent: InitialContent
    ): SpatialGridInstance

    suspend fun submitRepeatableTask(
        id: Long,
        fragmentShader: String,
        tileSize: TileSize,
        onEnd: suspend (Long) -> Unit
    ): UUID?
    fun remove(id: Long)
    suspend fun toByteArray(id: Long): ByteArray?
    suspend fun applyInputBuffer(id: Long)
    suspend fun applyDirtyInputBuffers()
    suspend fun putCells(
        id: Long, centerX: Int, centerY: Int,
        cellStateId: UByte, radius: Int
    ): Boolean

    suspend fun load(id: Long, dir: File)
    suspend fun save(id: Long, dir: File)
    suspend fun release()



}