package com.calmperson.api.gl.executor

interface OnRenderGlContextExecutor : GlContextExecutor {
    fun initialize(surface: Any)
}