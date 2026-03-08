package com.calmperson.api.gl.context

import com.calmperson.api.gl.NativeObject

interface OnRenderGlContext : NativeObject {
    fun initialize()
    fun setSurface(surface: Any)
    fun eglSwapBuffers()
    fun makeContextCurrent()

}