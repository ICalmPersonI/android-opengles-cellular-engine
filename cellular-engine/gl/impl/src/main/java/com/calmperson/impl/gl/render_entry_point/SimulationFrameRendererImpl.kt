package com.calmperson.impl.gl.render_entry_point

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.geomenty.RectFrame
import com.calmperson.api.gl.render_entry_point.SimulationFrameRenderer
import com.calmperson.api.gl.shader_program.ShaderProgram

class SimulationFrameRendererImpl : SimulationFrameRenderer {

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
        orthoCamera: OrthographicCamera, rectFrame: RectFrame, shaderProgram: ShaderProgram,
        left: Int, right: Int, top: Int, bottom: Int,
        lineColor: Color
    ) {
        draw(
            handle,
            orthoCamera.handle, rectFrame.handle, shaderProgram.handle,
            left, right, top, bottom,
            lineColor.toIntBits()
        )
    }


    override fun destroy() {
        destroy(handle)
    }

    private external fun draw(
        handle: Long,
        orthoCameraHandle: Long, rectFrameHandle: Long, shaderProgramHandle: Long,
        left: Int, right: Int, top: Int, bottom: Int,
        lineColorIntBits: Int
    )
    private external fun create(): Long
    private external fun destroy(handle: Long)
}