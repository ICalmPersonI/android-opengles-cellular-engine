package com.calmperson.spatial_grid.api

interface SpatialGridInputBuffer {
    fun isEmpty(): Boolean
    fun getTile(tileX: Int, tileY: Int): ByteArray?
    fun getTileVisibilityMask(tileX: Int, tileY: Int): ByteArray?
    fun copy(): SpatialGridInputBuffer
}