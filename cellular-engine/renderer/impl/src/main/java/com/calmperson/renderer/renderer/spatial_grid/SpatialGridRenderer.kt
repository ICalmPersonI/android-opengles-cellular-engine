package com.calmperson.renderer.renderer.spatial_grid

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.renderer.lookup_color_texture.LookupColorTexture
import com.calmperson.renderer.renderer.Renderer
import com.calmperson.spatial_grid.api.SpatialGrid
import com.calmperson.spatial_grid.api.SpatialGridBounds

internal interface SpatialGridRenderer : Renderer {
    fun draw(
        bounds: SpatialGridBounds, spatialGrid: SpatialGrid, orthographicCamera: OrthographicCamera,
        lookupColorTexture: LookupColorTexture,
        tileSize: Int
    )
}