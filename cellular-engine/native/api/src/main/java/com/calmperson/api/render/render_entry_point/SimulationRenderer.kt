package com.calmperson.api.render.render_entry_point

import com.calmperson.api.NativeObject
import com.calmperson.api.render.geomenty.UnitQuad
import com.calmperson.api.render.open_gl.OrthographicCamera
import com.calmperson.api.render.open_gl.ShaderProgram
import com.calmperson.api.spatial_grid.SpatialGrid

interface SimulationRenderer : NativeObject {
    fun draw(
        orthoCamera: OrthographicCamera, unitQuad: UnitQuad, shaderProgram: ShaderProgram, spatialGrid: SpatialGrid,
        left: Int, bottom: Int,
        minChunkX: Int, maxChunkX: Int, minChunkY: Int, maxChunkY: Int,
        cellColorsIntBits: IntArray
    )
}