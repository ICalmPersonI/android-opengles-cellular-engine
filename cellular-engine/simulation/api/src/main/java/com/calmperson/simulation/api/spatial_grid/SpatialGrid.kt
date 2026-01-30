package com.calmperson.simulation.api.spatial_grid

import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.simulation.api.tile.TileSize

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