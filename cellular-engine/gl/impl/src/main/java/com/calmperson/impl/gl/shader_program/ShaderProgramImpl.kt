package com.calmperson.impl.gl.shader_program

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.impl.gl.NativeObjectImpl
import com.calmperson.impl.gl.camera.OrthographicCameraImpl

internal class ShaderProgramImpl(
    private val vertexShaderStr: String,
    private val fragmentShaderStr: String
) : NativeObjectImpl(), ShaderProgram {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override suspend fun bind() {
        if (!isInitialized()) {
            val handle = create(vertexShaderStr, fragmentShaderStr)
            setHandle(handle)
        }
        bind(getHandle())
    }

    override suspend fun setUniform1i(key: String, v1: Int) {
        assertUseAfterFree()
        setUniform1i(getHandle(), key, v1)
    }

    override suspend fun setUniform2i(key: String, v1: Int, v2: Int) {
        assertUseAfterFree()
        setUniform2i(getHandle(), key, v1, v2)
    }

    override suspend fun setUniform1ui(key: String, v1: Int) {
        assertUseAfterFree()
        setUniform1ui(getHandle(), key, v1)
    }

    override suspend fun setUniform1f(key: String, v1: Float) {
        assertUseAfterFree()
        setUniform1f(getHandle(), key, v1)
    }

    override suspend fun setUniform2f(key: String, v1: Float, v2: Float) {
        assertUseAfterFree()
        setUniform2f(getHandle(), key, v1, v2)
    }

    override suspend fun setUniform4f(key: String, v1: Float, v2: Float, v3: Float, v4: Float) {
        setUniform4f(getHandle(), key, v1, v2, v3, v4)
    }

    override suspend fun setUniformProjectMat(key: String, camera: OrthographicCamera) {
        assertUseAfterFree()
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
    private external fun setUniform2i(handle: Long, key: String, v1: Int, v2: Int)
    private external fun setUniform1ui(handle: Long, key: String, v1: Int)
    private external fun setUniform1f(handle: Long, key: String, v1: Float)
    private external fun setUniform2f(handle: Long, key: String, v1: Float, v2: Float)
    private external fun setUniform4f(handle: Long, key: String, v1: Float, v2: Float, v3: Float, v4: Float)
    private external fun setUniformProjMat(handle: Long, key: String, cameraHandle: Long)
    private external fun create(vertexShaderStr: String, fragmentShaderStr: String): Long
    private external fun destroy(handle: Long)
}