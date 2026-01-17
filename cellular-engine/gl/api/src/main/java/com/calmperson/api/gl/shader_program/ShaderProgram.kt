package com.calmperson.api.gl.shader_program

import com.calmperson.api.gl.GlObject

interface ShaderProgram : GlObject {
    suspend fun setUniform1i(key: String, v1: Int)
    suspend fun setUniform2i(key: String, v1: Int, v2: Int)
}