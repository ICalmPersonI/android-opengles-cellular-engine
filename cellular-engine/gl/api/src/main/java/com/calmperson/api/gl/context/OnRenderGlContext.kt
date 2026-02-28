package com.calmperson.api.gl.context

import com.calmperson.api.gl.NativeObject

interface OnRenderGlContext : NativeObject {
    suspend fun initialize()
    suspend fun setSurface(surface: Any)
    suspend fun eglSwapBuffers()
    suspend fun makeContextCurrent()

}