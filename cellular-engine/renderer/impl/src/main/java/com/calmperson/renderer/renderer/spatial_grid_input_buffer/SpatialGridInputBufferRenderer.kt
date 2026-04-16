package com.calmperson.renderer.renderer.spatial_grid_input_buffer

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.layout.api.SpatialGridBounds
import com.calmperson.renderer.lookup_color_texture.LookupColorTexture
import com.calmperson.renderer.renderer.Renderer
import com.calmperson.spatial_grid.api.SpatialGridInputBuffer
import com.calmperson.spatial_grid.api.tile.TileSize

internal interface SpatialGridInputBufferRenderer : Renderer {
    fun draw(
        visibleTilesBounds: IntArray, bounds: SpatialGridBounds,
        orthographicCamera: OrthographicCamera, inputBuffer: SpatialGridInputBuffer,
        lookupColorTexture: LookupColorTexture,
        tileSize: TileSize
    )
}