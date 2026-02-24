package com.calmperson.spatial_grid.api

import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.spatial_grid.api.tile.TileSize

interface SpatialGrid {
    val width: Int
    val height: Int
    val tileSize: TileSize

    fun getSrcTextureHandle(): Long
    suspend fun bind()
    suspend fun bind(index: Int)
    suspend fun attach(fbo: FrameBufferObject)
    suspend fun dispose()
}