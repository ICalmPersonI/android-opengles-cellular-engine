package com.calmperson.spatial_grid.api

import com.calmperson.api.gl.gl_object.GlObject
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.spatial_grid.api.tile.TileSize

interface SpatialGrid {
    val width: Int
    val height: Int
    val tileSize: TileSize

    fun bind()
    fun bind(index: Int)
    fun attach(fbo: FrameBufferObject, index: Int)
    fun release(): Array<GlObject>
}