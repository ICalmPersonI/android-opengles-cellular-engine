package com.calmperson.api.gl.shader_program

import com.calmperson.api.gl.NativeObject

interface ShaderProgram : NativeObject {
    fun bind()
    fun setUniform1i(key: String, v1: Int)
    fun setUniform2i(key: String, v1: Int, v2: Int)
}