package com.calmperson.api.gl.shader_program

import com.calmperson.api.gl.GlObject
import com.calmperson.api.gl.camera.OrthographicCamera

interface ShaderProgram : GlObject {
    suspend fun setUniform1i(key: String, v1: Int)
    suspend fun setUniform2i(key: String, v1: Int, v2: Int)
    suspend fun setUniform1ui(key: String, v1: Int)
    suspend fun setUniform1f(key: String, v1: Float)
    suspend fun setUniform2f(key: String, v1: Float, v2: Float)
    suspend fun setUniform4f(key: String, v1: Float, v2: Float, v3: Float, v4: Float)
    suspend fun setUniformProjectMat(key: String, camera: OrthographicCamera)
}