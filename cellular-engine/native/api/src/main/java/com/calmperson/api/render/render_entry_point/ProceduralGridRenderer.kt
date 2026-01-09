package com.calmperson.api.render.render_entry_point

import com.calmperson.api.NativeObject
import com.calmperson.api.render.Color
import com.calmperson.api.render.geomenty.FullscreenQuad
import com.calmperson.api.render.open_gl.OrthographicCamera
import com.calmperson.api.render.open_gl.ShaderProgram

interface ProceduralGridRenderer : NativeObject {
    fun draw(
        orthoCamera: OrthographicCamera, fullScreenQuad: FullscreenQuad, shaderProgram: ShaderProgram,
        lineColor: Color
    )
}