package com.calmperson.api.gl.executor

import com.calmperson.api.gl.gl_object.context.OnRenderGlContext


interface OffRenderGlContextExecutor : GlContextExecutor {
    fun initialize(onRenderGlContext: OnRenderGlContext)
}