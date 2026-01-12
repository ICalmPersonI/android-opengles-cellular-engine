package com.calmperson.impl.gl.render_entry_point

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.geomenty.UnitQuad
import com.calmperson.api.gl.render_entry_point.SimulationRenderer
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.api.gl.texture.Texture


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
        orthoCamera: OrthographicCamera, unitQuad: UnitQuad, shaderProgram: ShaderProgram,
        colorIndicesTextureHandle: Long,
        left: Int, top: Int, right: Int, bottom: Int,
        width: Int, height: Int,
        cellColorsIntBits: IntArray
    ) {
        draw(
            handle,
            orthoCamera.handle, unitQuad.handle, shaderProgram.handle,
            colorIndicesTextureHandle,
            left, top, right, bottom,
            width, height,
            cellColorsIntBits
        )
    }


    override fun destroy() {
        destroy(handle)
    }

    private external fun draw(
        handle: Long,
        orthoCameraHandle: Long, unitQuadHandle: Long, shaderProgramHandle: Long,
        colorIndicesTextureHandle: Long,
        left: Int, top: Int, right: Int, bottom: Int,
        width: Int, height: Int,
        cellColorsIntBits: IntArray
    )
    private external fun create(): Long
    private external fun destroy(handle: Long)

}