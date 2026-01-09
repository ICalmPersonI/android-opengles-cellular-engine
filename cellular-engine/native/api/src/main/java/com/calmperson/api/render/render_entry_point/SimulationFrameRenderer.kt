package com.calmperson.api.render.render_entry_point

import com.calmperson.api.NativeObject
import com.calmperson.api.render.Color
import com.calmperson.api.render.geomenty.RectFrame
import com.calmperson.api.render.open_gl.OrthographicCamera
import com.calmperson.api.render.open_gl.ShaderProgram

interface SimulationFrameRenderer : NativeObject {
    fun draw(
        orthoCamera: OrthographicCamera, rectFrame: RectFrame, shaderProgram: ShaderProgram,
        left: Int, right: Int, top: Int, bottom: Int,
        lineColor: Color
    )
}