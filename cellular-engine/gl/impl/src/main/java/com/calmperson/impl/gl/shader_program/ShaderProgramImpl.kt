package com.calmperson.impl.gl.shader_program

import com.calmperson.api.gl.shader_program.ShaderProgram

class ShaderProgramImpl : ShaderProgram {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override val handle: Long

    constructor(vertexShaderStr: String, fragmentShaderStr: String) {
        this.handle = create(vertexShaderStr, fragmentShaderStr)
    }

    override fun bind() {
        bind(handle)
    }

    override fun setUniformI(key: String, value: Int) {
        setUniformI(handle, key, value)
    }

    override fun destroy() {
        destroy(handle)
    }

    private external fun bind(handle: Long)
    private external fun setUniformI(handle: Long, key: String, value: Int)
    private external fun create(vertexShaderStr: String, fragmentShaderStr: String): Long
    private external fun destroy(handle: Long)
}