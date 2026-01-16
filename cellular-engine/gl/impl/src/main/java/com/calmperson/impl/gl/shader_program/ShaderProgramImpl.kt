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

    override fun setUniform1i(key: String, v1: Int) {
        setUniform1i(handle, key, v1)
    }

    override fun setUniform2i(key: String, v1: Int, v2: Int) {
        setUniform2i(handle, key, v1, v2)
    }

    override fun destroy() {
        destroy(handle)
    }

    private external fun bind(handle: Long)
    private external fun setUniform1i(handle: Long, key: String, v1: Int)
    private external fun setUniform2i(handle: Long, key: String, v1: Int, v2: Int)
    private external fun create(vertexShaderStr: String, fragmentShaderStr: String): Long
    private external fun destroy(handle: Long)
}