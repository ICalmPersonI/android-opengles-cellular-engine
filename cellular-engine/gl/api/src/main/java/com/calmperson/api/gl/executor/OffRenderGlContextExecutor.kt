package com.calmperson.api.gl.executor

import com.calmperson.api.gl.context.OnRenderGlContext


interface OffRenderGlContextExecutor : GlContextExecutor {
    fun initialize(onRenderGlContext: OnRenderGlContext)
}