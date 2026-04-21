package com.calmperson.layout.api

interface SpatialGridBoundsProvider {
    suspend fun get(id: Long): SpatialGridBounds?
    suspend fun get(x: Int, y: Int): SpatialGridBounds?
    suspend fun get(minX: Int, minY: Int, maxX: Int, maxY: Int): List<SpatialGridBounds>
    suspend fun get(bounds: IntArray): List<SpatialGridBounds>
    suspend fun getAll(): List<SpatialGridBounds>
}