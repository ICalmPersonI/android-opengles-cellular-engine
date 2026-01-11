package com.calmperson.impl.gl.render_entry_point

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.geomenty.FullscreenQuad
import com.calmperson.api.gl.render_entry_point.ProceduralGridRenderer
import com.calmperson.api.gl.shader_program.ShaderProgram

class ProceduralGridRendererImpl : ProceduralGridRenderer {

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
        orthoCamera: OrthographicCamera, fullScreenQuad: FullscreenQuad, shaderProgram: ShaderProgram,
        lineColor: Color
    ) {
        draw(
            handle,
            orthoCamera.handle, fullScreenQuad.handle, shaderProgram.handle,
            lineColor.toIntBits()
        )
    }

    override fun destroy() {
        destroy(handle)
    }

    private external fun draw(
        handle: Long,
        orthoCameraHandle: Long, fullScreenQuadHandle: Long, shaderProgramHandle: Long,
        lineColorIntBits: Int
    )
    private external fun create(): Long
    private external fun destroy(handle: Long)
}