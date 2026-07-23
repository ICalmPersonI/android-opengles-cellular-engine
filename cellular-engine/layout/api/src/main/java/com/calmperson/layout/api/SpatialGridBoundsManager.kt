package com.calmperson.layout.api

interface SpatialGridBoundsManager : SpatialGridBoundsProvider {
    suspend fun create(
        id: Long,
        x: Int, y: Int,
        width: Int, height: Int,
    ): SpatialGridBounds
    suspend fun set(id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int)
    suspend fun move(id: Long, x: Int, y: Int, width: Int = -1, height: Int = -1)
    suspend fun delete(id: Long): Boolean
    fun release()
}