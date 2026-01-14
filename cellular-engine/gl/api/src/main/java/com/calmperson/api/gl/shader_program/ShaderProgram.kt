package com.calmperson.api.gl.shader_program

import com.calmperson.api.gl.NativeObject

interface ShaderProgram : NativeObject {
    fun bind()
    fun setUniformI(key: String, value: Int)
}