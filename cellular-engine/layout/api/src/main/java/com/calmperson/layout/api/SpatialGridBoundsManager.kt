package com.calmperson.layout.api

import java.io.File

interface SpatialGridBoundsManager : SpatialGridBoundsProvider {
    suspend fun create(
        id: Long,
        x: Int, y: Int,
        width: Int, height: Int,
    ): SpatialGridBounds
    suspend fun move(id: Long, x: Int, y: Int, width: Int = -1, height: Int = -1)
    suspend fun delete(id: Long): Boolean
    suspend fun save(id: Long, dir: File)
    suspend fun load(id: Long, dir: File)

    suspend fun dispose()
}