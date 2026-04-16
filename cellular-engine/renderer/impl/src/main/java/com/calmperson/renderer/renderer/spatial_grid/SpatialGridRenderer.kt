package com.calmperson.renderer.renderer.spatial_grid

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.layout.api.SpatialGridBounds
import com.calmperson.renderer.lookup_color_texture.LookupColorTexture
import com.calmperson.renderer.renderer.Renderer
import com.calmperson.spatial_grid.api.SpatialGrid

internal interface SpatialGridRenderer : Renderer {
    fun draw(
        bounds: SpatialGridBounds, spatialGrid: SpatialGrid, orthographicCamera: OrthographicCamera,
        lookupColorTexture: LookupColorTexture,
        tileSize: Int
    )
}