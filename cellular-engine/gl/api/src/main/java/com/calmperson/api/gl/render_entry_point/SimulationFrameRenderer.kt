package com.calmperson.api.gl.render_entry_point

import com.calmperson.api.gl.NativeObject
import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.geomenty.RectFrame
import com.calmperson.api.gl.shader_program.ShaderProgram

interface SimulationFrameRenderer : NativeObject {
    fun draw(
        orthoCamera: OrthographicCamera, rectFrame: RectFrame, shaderProgram: ShaderProgram,
        left: Int, right: Int, top: Int, bottom: Int,
        lineColor: Color
    )
}