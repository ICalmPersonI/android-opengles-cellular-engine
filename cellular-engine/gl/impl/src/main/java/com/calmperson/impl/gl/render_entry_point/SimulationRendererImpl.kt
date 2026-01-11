package com.calmperson.impl.gl.render_entry_point

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.geomenty.UnitQuad
import com.calmperson.api.gl.render_entry_point.SimulationRenderer
import com.calmperson.api.gl.shader_program.ShaderProgram


class SimulationRendererImpl : SimulationRenderer {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override val handle: Long

    constructor() {
        this.handle = create()
    }

    override fun draw(
        orthoCamera: OrthographicCamera, unitQuad: UnitQuad, shaderProgram: ShaderProgram, srcPtr: Long, srcWidht: Int,
        left: Int, bottom: Int,
        minChunkX: Int, maxChunkX: Int, minChunkY: Int, maxChunkY: Int,
        cellColorsIntBits: IntArray
    ) {
        draw(
            handle,
            orthoCamera.handle, unitQuad.handle, shaderProgram.handle, srcPtr, srcWidht,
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
        orthoCameraHandle: Long, unitQuadHandle: Long, shaderProgramHandle: Long, srcPtr: Long, srcWidth: Int,
        left: Int, bottom: Int,
        minChunkX: Int, maxChunkX: Int, minChunkY: Int, maxChunkY: Int,
        cellColorsIntBits: IntArray
    )
    private external fun create(): Long
    private external fun destroy(handle: Long)

}