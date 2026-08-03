package com.calmperson.layout.api

import it.unimi.dsi.fastutil.objects.ObjectArrayList

interface SpatialGridBoundsProvider {
    fun get(id: Long): SpatialGridBounds
    fun get(x: Int, y: Int): SpatialGridBounds?
    fun get(minX: Int, minY: Int, maxX: Int, maxY: Int): List<SpatialGridBounds>
    fun get(minX: Int, minY: Int, maxX: Int, maxY: Int, buffer: ObjectArrayList<SpatialGridBounds>)
    fun getAll(): List<SpatialGridBounds>
}