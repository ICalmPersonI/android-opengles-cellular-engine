package com.calmperson.spatial_grid.api.grid

import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject

interface SpatialGrid {
    val width: Int
    val height: Int

    fun getSrcTextureHandle(): Long
    suspend fun bind()
    suspend fun attach(fbo: FrameBufferObject)
    suspend fun dispose()
}