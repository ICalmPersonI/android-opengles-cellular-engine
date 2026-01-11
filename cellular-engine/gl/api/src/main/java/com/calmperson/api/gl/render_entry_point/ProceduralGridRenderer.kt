package com.calmperson.api.gl.render_entry_point

import com.calmperson.api.gl.NativeObject
import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.geomenty.FullscreenQuad
import com.calmperson.api.gl.shader_program.ShaderProgram

interface ProceduralGridRenderer : NativeObject {
    fun draw(
        orthoCamera: OrthographicCamera, fullScreenQuad: FullscreenQuad, shaderProgram: ShaderProgram,
        lineColor: Color
    )
}