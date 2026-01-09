package com.calmperson.api.spatial_grid

interface MutableSpatialGridFactory {
    fun create(widthInChunks: Int, heightInChunks: Int): MutableSpatialGrid
}