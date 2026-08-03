package com.calmperson.layout.api

interface SpatialGridBoundsManager : SpatialGridBoundsProvider {
    fun create(
        id: Long,
        x: Int, y: Int,
        width: Int, height: Int,
    ): SpatialGridBounds
    fun set(id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int)
    fun move(id: Long, x: Int, y: Int, width: Int = -1, height: Int = -1)
    fun delete(id: Long)
    fun release()
}