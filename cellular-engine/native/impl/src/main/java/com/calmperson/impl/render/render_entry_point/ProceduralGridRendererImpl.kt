package com.calmperson.impl.render.render_entry_point

import com.calmperson.api.render.Color
import com.calmperson.api.render.geomenty.FullscreenQuad
import com.calmperson.api.render.open_gl.OrthographicCamera
import com.calmperson.api.render.open_gl.ShaderProgram
import com.calmperson.api.render.render_entry_point.ProceduralGridRenderer

class ProceduralGridRendererImpl : ProceduralGridRenderer {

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