package com.calmperson.api.gl.gl_object.context


interface OffRenderGlContext {
    fun initialize(onRenderGlContext: OnRenderGlContext)
    fun makeContextCurrent()

    fun destroy()

}