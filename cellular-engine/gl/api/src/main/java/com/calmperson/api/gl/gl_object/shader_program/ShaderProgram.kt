package com.calmperson.api.gl.gl_object.shader_program

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.Bindable

/**
 * A wrapper for a shader program that combines a vertex shader and a fragment shader.
 */
interface ShaderProgram : Bindable {
    /**
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [ShaderProgram] is bound before invoking this method.
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun setUniform1i(key: String, v1: Int)
    /**
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [ShaderProgram] is bound before invoking this method.
     *
     * Unlike [setUniform1ui], this method does not throw if the uniform is not found.
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun setUniform1iOptional(key: String, v1: Int)
    /**
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [ShaderProgram] is bound before invoking this method.
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun setUniform2i(key: String, v1: Int, v2: Int)

    /**
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [ShaderProgram] is bound before invoking this method.
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun setUniform2iOptional(key: String, v1: Int, v2: Int)
    /**
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [ShaderProgram] is bound before invoking this method.
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun setUniform1ui(key: String, v1: Int)
    /**
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [ShaderProgram] is bound before invoking this method.
     *
     * Unlike [setUniform1ui], this method does not throw if the uniform is not found.
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun setUniform1uiOptional(key: String, v1: Int)
    /**
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [ShaderProgram] is bound before invoking this method.
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun setUniform1f(key: String, v1: Float)
    /**
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [ShaderProgram] is bound before invoking this method.
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun setUniform2f(key: String, v1: Float, v2: Float)
    /**
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [ShaderProgram] is bound before invoking this method.
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun setUniform4f(key: String, v1: Float, v2: Float, v3: Float, v4: Float)
    /**
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [ShaderProgram] is bound before invoking this method.
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun setUniformProjectMat(key: String, camera: OrthographicCamera)

}