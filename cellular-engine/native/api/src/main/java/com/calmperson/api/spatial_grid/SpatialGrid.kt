package com.calmperson.api.spatial_grid

import com.calmperson.api.NativeObject

interface SpatialGrid : NativeObject {
    fun getWidth(): Int
    fun getChunksPtr(): Long
}