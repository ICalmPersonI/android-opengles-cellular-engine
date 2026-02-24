package com.calmperson.spatial_grid.api


interface SpatialGridInstanceProvider {
    suspend fun get(id: Long): SpatialGridInstance?
}