package com.calmperson.render.renderer.spatial_grid_frame

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.layout.api.SpatialGridBounds
import com.calmperson.render.renderer.Renderer

internal interface SpatialGridFrameRenderer : Renderer {
    fun draw(bounds: SpatialGridBounds, orthographicCamera: OrthographicCamera, lineColor: Color, tileSize: Int)
}