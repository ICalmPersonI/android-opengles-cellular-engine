package com.calmperson.spatial_grid.api

import com.calmperson.api.gl.color.Color
import kotlinx.coroutines.CompletableDeferred
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface SpatialGridManager : SpatialGridProvider {

    companion object {
        const val TILE_SIZE = 256
        val AVAILABLE_SPATIAL_GRID_SIZES = intArrayOf(
            256, 512, 1024, 2048, 4096, 8192, 16384
        )
    }

    suspend fun setColorScheme(colors: List<Color>)
    suspend fun submitTransitionTask(
        fragmentShader: String,
        onEnd: (Int) -> Unit
    ): Uuid
    suspend fun submitRepeatableTransitionTask(
        fragmentShader: String,
        onEnd: (Int) -> Unit
    ): Uuid
    suspend fun submitTask(
        fragmentShader: String,
        onEnd: (Int) -> Unit
    ): Uuid
    suspend fun cancelTask(taskId: Uuid)
    suspend fun applyByteArray(byteArray: ByteArray)
    suspend fun toByteArray(): ByteArray
    suspend fun applyInputBuffer(): CompletableDeferred<Unit>
    suspend fun release(): CompletableDeferred<Unit>
    fun putCells(
        centerX: Int, centerY: Int,
        cellState: UByte, radius: Int
    )
}