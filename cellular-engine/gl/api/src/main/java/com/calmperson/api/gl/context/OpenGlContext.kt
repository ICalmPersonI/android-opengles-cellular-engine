package com.calmperson.api.gl.context

import com.calmperson.api.gl.NativeObject

interface OpenGlContext : NativeObject {
    fun initialize()
    fun initializeAsOffRender()
    fun setSurface(surface: Any)
    fun eglSwapBuffers()
}