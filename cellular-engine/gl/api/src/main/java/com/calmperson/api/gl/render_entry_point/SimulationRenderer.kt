package com.calmperson.api.gl.render_entry_point

import com.calmperson.api.gl.NativeObject
import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.geomenty.UnitQuad
import com.calmperson.api.gl.shader_program.ShaderProgram

interface SimulationRenderer : NativeObject {
    fun draw(
        orthoCamera: OrthographicCamera, unitQuad: UnitQuad, shaderProgram: ShaderProgram,
        colorIndicesTextureHandle: Long,
        left: Int, top: Int, right: Int, bottom: Int, chunkSize: Int,
        minChunkX: Int, maxChunkX: Int, minChunkY: Int, maxChunkY: Int,
        cellColorsIntBits: IntArray
    )
}