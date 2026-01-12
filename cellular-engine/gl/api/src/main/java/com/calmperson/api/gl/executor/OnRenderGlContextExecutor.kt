package com.calmperson.api.gl.executor

import com.calmperson.api.gl.context.OnRenderGlContext

interface OnRenderGlContextExecutor : GlContextExecutor {
    val glContext: OnRenderGlContext
    fun initialize(surface: Any)
    suspend fun eglSwapBuffers()
}