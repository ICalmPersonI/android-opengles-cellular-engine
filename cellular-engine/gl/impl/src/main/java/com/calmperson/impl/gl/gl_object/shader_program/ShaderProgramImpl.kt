package com.calmperson.impl.gl.gl_object.shader_program

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.gl_object.shader_program.ShaderProgram
import com.calmperson.impl.gl.NativeObject
import com.calmperson.impl.gl.camera.OrthographicCameraImpl

internal class ShaderProgramImpl(
    private val vertexShaderStr: String,
    private val fragmentShaderStr: String
) : NativeObject(), ShaderProgram {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override fun bind() {
        if (!isInitialized()) {
            super.initialize(create(vertexShaderStr, fragmentShaderStr))
        }
        bind(getHandle())
    }

    override fun setUniform1i(key: String, v1: Int) {
        setUniform1i(getHandle(), key, v1)
    }

    override fun setUniform1iOptional(key: String, v1: Int) {
        setUniform1iOptional(getHandle(), key, v1)
    }

    override fun setUniform2i(key: String, v1: Int, v2: Int) {
        setUniform2i(getHandle(), key, v1, v2)
    }

    override fun setUniform2iOptional(key: String, v1: Int, v2: Int) {
        setUniform2iOptional(getHandle(), key, v1, v2)
    }

    override fun setUniform1ui(key: String, v1: Int) {
        setUniform1ui(getHandle(), key, v1)
    }

    override fun setUniform1uiOptional(key: String, v1: Int) {
        setUniform1uiOptional(getHandle(), key, v1)
    }

    override fun setUniform1f(key: String, v1: Float) {
        setUniform1f(getHandle(), key, v1)
    }

    override fun setUniform2f(key: String, v1: Float, v2: Float) {
        setUniform2f(getHandle(), key, v1, v2)
    }

    override fun setUniform4f(key: String, v1: Float, v2: Float, v3: Float, v4: Float) {
        setUniform4f(getHandle(), key, v1, v2, v3, v4)
    }

    override fun setUniformProjectMat(key: String, camera: OrthographicCamera) {
        assertType<OrthographicCameraImpl>(camera)
        setUniformProjMat(getHandle(), key, (camera as OrthographicCameraImpl).getHandle())
    }

    override fun destroy() {
        onDestroy { handle ->
            destroy(handle)
        }
    }

    private external fun bind(handle: Long)
    private external fun setUniform1i(handle: Long, key: String, v1: Int)
    private external fun setUniform1iOptional(handle: Long, key: String, v1: Int)
    private external fun setUniform2i(handle: Long, key: String, v1: Int, v2: Int)
    private external fun setUniform2iOptional(handle: Long, key: String, v1: Int, v2: Int)
    private external fun setUniform1ui(handle: Long, key: String, v1: Int)
    private external fun setUniform1uiOptional(handle: Long, key: String, v1: Int)
    private external fun setUniform1f(handle: Long, key: String, v1: Float)
    private external fun setUniform2f(handle: Long, key: String, v1: Float, v2: Float)
    private external fun setUniform4f(handle: Long, key: String, v1: Float, v2: Float, v3: Float, v4: Float)
    private external fun setUniformProjMat(handle: Long, key: String, cameraHandle: Long)
    private external fun create(vertexShaderStr: String, fragmentShaderStr: String): Long
    private external fun destroy(handle: Long)
}