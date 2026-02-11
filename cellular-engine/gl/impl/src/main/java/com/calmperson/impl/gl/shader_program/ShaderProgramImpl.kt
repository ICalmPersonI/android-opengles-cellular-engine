package com.calmperson.impl.gl.shader_program

import com.calmperson.api.gl.assertInitialized
import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.shader_program.ShaderProgram

internal class ShaderProgramImpl(
    private val vertexShaderStr: String,
    private val fragmentShaderStr: String
) : ShaderProgram {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override val handle: Long
        get() = _handle

    private var _handle: Long = -1L

    override suspend fun bind() {
        if (_handle == -1L) {
            _handle = create(vertexShaderStr, fragmentShaderStr)
        }
        bind(handle)
    }

    override suspend fun setUniform1i(key: String, v1: Int) {
        assertInitialized<ShaderProgram>()
        setUniform1i(handle, key, v1)
    }

    override suspend fun setUniform2i(key: String, v1: Int, v2: Int) {
        assertInitialized<ShaderProgram>()
        setUniform2i(handle, key, v1, v2)
    }

    override suspend fun setUniform1ui(key: String, v1: Int) {
        assertInitialized<ShaderProgram>()
        setUniform1ui(handle, key, v1)
    }

    override suspend fun setUniform1f(key: String, v1: Float) {
        assertInitialized<ShaderProgram>()
        setUniform1f(handle, key, v1)
    }

    override suspend fun setUniform2f(key: String, v1: Float, v2: Float) {
        assertInitialized<ShaderProgram>()
        setUniform2f(handle, key, v1, v2)
    }

    override suspend fun setUniform4f(key: String, v1: Float, v2: Float, v3: Float, v4: Float) {
        setUniform4f(handle, key, v1, v2, v3, v4)
    }

    override suspend fun setUniformProjectMat(key: String, camera: OrthographicCamera) {
        assertInitialized<ShaderProgram>()
        setUniformProjMat(handle, key, camera.handle)
    }

    override suspend fun destroy() {
        assertInitialized<ShaderProgram>()
        destroy(handle)
    }

    private external fun bind(handle: Long)
    private external fun setUniform1i(handle: Long, key: String, v1: Int)
    private external fun setUniform2i(handle: Long, key: String, v1: Int, v2: Int)
    private external fun setUniform1ui(handle: Long, key: String, v1: Int)
    private external fun setUniform1f(handle: Long, key: String, v1: Float)
    private external fun setUniform2f(handle: Long, key: String, v1: Float, v2: Float)
    private external fun setUniform4f(handle: Long, key: String, v1: Float, v2: Float, v3: Float, v4: Float)
    private external fun setUniformProjMat(handle: Long, key: String, cameraHandle: Long)
    private external fun create(vertexShaderStr: String, fragmentShaderStr: String): Long
    private external fun destroy(handle: Long)
}