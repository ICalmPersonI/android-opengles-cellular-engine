package com.calmperson.api.gl.gl_object.context

interface OnRenderGlContext {
    fun initialize()
    fun setSurface(surface: Any)
    fun eglSwapBuffers()
    fun makeContextCurrent()

    fun destroy()

}