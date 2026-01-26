package com.calmperson.simulation.api.spatial_grid

import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject

interface SpatialGrid {
    val width: Int
    val height: Int

    fun getSrcTextureHandle(): Long
    suspend fun bind()
    suspend fun bind(index: Int)
    suspend fun attach(fbo: FrameBufferObject)
    suspend fun dispose()
}