package com.calmperson.spatial_grid.api


interface SpatialGridProvider {
    fun get(): SpatialGridContext
}