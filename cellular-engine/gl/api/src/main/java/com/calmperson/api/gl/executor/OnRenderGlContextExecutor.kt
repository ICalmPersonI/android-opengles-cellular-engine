package com.calmperson.api.gl.executor

import com.calmperson.api.gl.gl_object.context.OnRenderGlContext

interface OnRenderGlContextExecutor : GlContextExecutor {
    val glContext: OnRenderGlContext
    fun initialize(surface: Any)
    fun eglSwapBuffers()
}