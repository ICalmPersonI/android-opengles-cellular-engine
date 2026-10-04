package com.calmperson.renderer.renderer.spatial_grid_frame

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.renderer.renderer.Renderer
import com.calmperson.spatial_grid.api.SpatialGridBounds

internal interface SpatialGridFrameRenderer : Renderer {
    fun draw(bounds: SpatialGridBounds, orthographicCamera: OrthographicCamera, lineColor: Color, tileSize: Int)
}