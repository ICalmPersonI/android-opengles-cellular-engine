package com.calmperson.api.gl.shader_program

import com.calmperson.api.gl.GlObject
import com.calmperson.api.gl.camera.OrthographicCamera

interface ShaderProgram : GlObject {
    fun setUniform1i(key: String, v1: Int)
    fun setUniform2i(key: String, v1: Int, v2: Int)
    fun setUniform1ui(key: String, v1: Int)
    fun setUniform1f(key: String, v1: Float)
    fun setUniform2f(key: String, v1: Float, v2: Float)
    fun setUniform4f(key: String, v1: Float, v2: Float, v3: Float, v4: Float)
    fun setUniformProjectMat(key: String, camera: OrthographicCamera)
}