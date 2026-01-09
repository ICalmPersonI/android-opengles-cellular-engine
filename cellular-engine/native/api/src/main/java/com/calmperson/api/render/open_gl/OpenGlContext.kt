package com.calmperson.api.render.open_gl

import com.calmperson.api.NativeObject

interface OpenGlContext : NativeObject {
    fun initialize()
    fun setSurface(surface: Any)
    fun eglSwapBuffers()
}