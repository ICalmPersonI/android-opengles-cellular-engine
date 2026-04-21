package com.calmperson.spatial_grid.api


interface SpatialGridInstanceProvider {
    fun get(id: Long): SpatialGridInstance?
    fun getAll(): List<SpatialGridInstance>
}