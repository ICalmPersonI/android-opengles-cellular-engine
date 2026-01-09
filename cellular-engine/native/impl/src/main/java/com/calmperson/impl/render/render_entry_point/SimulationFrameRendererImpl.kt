package com.calmperson.impl.render.render_entry_point

import com.calmperson.api.render.Color
import com.calmperson.api.render.geomenty.RectFrame
import com.calmperson.api.render.open_gl.OrthographicCamera
import com.calmperson.api.render.open_gl.ShaderProgram
import com.calmperson.api.render.render_entry_point.SimulationFrameRenderer

class SimulationFrameRendererImpl : SimulationFrameRenderer {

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