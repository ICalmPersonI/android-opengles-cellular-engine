package com.calmperson.renderer.renderer.spatial_grid_input_buffer

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.renderer.lookup_color_texture.LookupColorTexture
import com.calmperson.renderer.renderer.Renderer
import com.calmperson.spatial_grid.api.SpatialGridBounds
import com.calmperson.spatial_grid.api.SpatialGridInputBuffer

internal interface SpatialGridInputBufferRenderer : Renderer {
    fun draw(
        visibleTileBounds: IntArray, bounds: SpatialGridBounds,
        orthographicCamera: OrthographicCamera, inputBuffer: SpatialGridInputBuffer,
        lookupColorTexture: LookupColorTexture,
        tileSize: Int
    )
}