package com.calmperson.impl.render.open_gl

import com.calmperson.api.render.open_gl.ShaderProgram

class ShaderProgramImpl : ShaderProgram {

    companion object {
        init {
            System.loadLibrary("native_impl")
        }
    }

    override val handle: Long

    constructor(vertexShaderStr: String, fragmentShaderStr: String) {
        this.handle = create(vertexShaderStr, fragmentShaderStr)
    }

    override fun bind() {
        bind(handle)
    }

    override fun destroy() {
        destroy(handle)
    }

    private external fun bind(handle: Long)
    private external fun create(vertexShaderStr: String, fragmentShaderStr: String): Long
    private external fun destroy(handle: Long)
}