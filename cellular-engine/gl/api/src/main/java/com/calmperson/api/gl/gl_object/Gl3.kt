package com.calmperson.api.gl.gl_object

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope

interface Gl3 {
    /**
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun glViewport(x: Float, y: Float, width: Float, height: Float)
    /**
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun getMaxTextureSize(): Int
    /**
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun glClear()
}