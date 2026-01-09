package com.calmperson.impl.render.render_entry_point

import com.calmperson.api.render.geomenty.UnitQuad
import com.calmperson.api.render.open_gl.OrthographicCamera
import com.calmperson.api.render.open_gl.ShaderProgram
import com.calmperson.api.render.render_entry_point.SimulationRenderer
import com.calmperson.api.spatial_grid.SpatialGrid

class SimulationRendererImpl : SimulationRenderer {

    companion object {
        init {
            System.loadLibrary("native_impl")
        }
    }

    override val handle: Long

    constructor() {
        this.handle = create()
    }

    override fun draw(
        orthoCamera: OrthographicCamera, unitQuad: UnitQuad, shaderProgram: ShaderProgram, spatialGrid: SpatialGrid,
        left: Int, bottom: Int,
        minChunkX: Int, maxChunkX: Int, minChunkY: Int, maxChunkY: Int,
        cellColorsIntBits: IntArray
    ) {
        draw(
            handle,
            orthoCamera.handle, unitQuad.handle, shaderProgram.handle, spatialGrid.handle,
            left, bottom,
            minChunkX, maxChunkX, minChunkY, maxChunkY,
            cellColorsIntBits
        )
    }


    override fun destroy() {
        destroy(handle)
    }

    private external fun draw(
        handle: Long,
        orthoCameraHandle: Long, unitQuadHandle: Long, shaderProgramHandle: Long, spatialGridHandle: Long,
        left: Int, bottom: Int,
        minChunkX: Int, maxChunkX: Int, minChunkY: Int, maxChunkY: Int,
        cellColorsIntBits: IntArray
    )
    private external fun create(): Long
    private external fun destroy(handle: Long)

}