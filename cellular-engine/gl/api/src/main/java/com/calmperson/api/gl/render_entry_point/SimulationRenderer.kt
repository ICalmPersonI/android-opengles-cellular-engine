package com.calmperson.api.gl.render_entry_point

import com.calmperson.api.gl.NativeObject
import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.geomenty.UnitQuad
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.api.gl.texture.Texture

interface SimulationRenderer : NativeObject {
    fun draw(
        orthoCamera: OrthographicCamera, unitQuad: UnitQuad, shaderProgram: ShaderProgram,
        colorIndicesTextureHandle: Long,
        left: Int, top: Int, right: Int, bottom: Int,
        width: Int, height: Int,
        cellColorsIntBits: IntArray
    )
}