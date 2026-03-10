package com.calmperson.api.gl.gl_object.context

interface OnRenderGlContext {
    fun initialize(surface: Any)
    fun eglSwapBuffers()
    fun destroy()
}