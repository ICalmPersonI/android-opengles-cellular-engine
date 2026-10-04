package com.calmperson.spatial_grid.api

import com.calmperson.api.gl.color.Color
import com.calmperson.spatial_grid.api.tile.TileArray
import kotlinx.coroutines.CompletableDeferred
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface SpatialGridManager : SpatialGridProvider {
    suspend fun setColorScheme(colors: List<Color>)
    suspend fun submitTask(
        fragmentShader: String,
        onEnd: (Int) -> Unit
    ): Uuid
    suspend fun submitRepeatableTask(
        fragmentShader: String,
        onEnd: (Int) -> Unit
    ): Uuid
    suspend fun cancelTask(taskId: Uuid)
    suspend fun fillWith(spatialGridContent: SpatialGridContent)
    suspend fun applyByteArray(byteArray: ByteArray)
    suspend fun toByteArray(): ByteArray
    suspend fun applyInputBuffer(): CompletableDeferred<Unit>
    suspend fun release(): CompletableDeferred<Unit>
    fun putCells(
        centerX: Int, centerY: Int,
        cellState: UByte, radius: Int
    )
}