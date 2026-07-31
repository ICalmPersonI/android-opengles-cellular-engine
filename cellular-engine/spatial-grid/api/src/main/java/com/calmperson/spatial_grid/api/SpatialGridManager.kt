package com.calmperson.spatial_grid.api

import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable
import com.calmperson.spatial_grid.api.tile.TileSize
import kotlinx.coroutines.CompletableDeferred
import java.util.UUID

interface SpatialGridManager : SpatialGridInstanceProvider {
    suspend fun create(
        id: Long,
        tileSize: TileSize, widthInTiles: Int, heightInTiles: Int,
        spatialGridInitialContent: SpatialGridContent
    ): SpatialGridInstance
    suspend fun submitTask(
        id: Long,
        fragmentShader: String,
        tileSize: TileSize,
        onEnd: suspend (Int) -> Unit
    ): UUID?
    suspend fun submitRepeatableTask(
        id: Long,
        fragmentShader: String,
        tileSize: TileSize,
        onEnd: suspend (Int) -> Unit
    ): UUID?
    suspend fun delete(id: Long)
    suspend fun setCellStateColorTable(id: Long, table: CellStateColorTable)
    suspend fun fillWith(id: Long, spatialGridContent: SpatialGridContent)
    suspend fun applyByteArray(id: Long, byteArray: ByteArray)
    suspend fun toByteArray(id: Long): ByteArray?
    suspend fun applyInputBuffer(id: Long): CompletableDeferred<Unit>
    suspend fun applyDirtyInputBuffers()
    suspend fun putCells(
        id: Long, centerX: Int, centerY: Int,
        cellStateId: UByte, radius: Int
    ): Boolean
    suspend fun release(): CompletableDeferred<Unit>
}