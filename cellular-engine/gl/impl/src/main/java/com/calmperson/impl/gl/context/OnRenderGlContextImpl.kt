package com.calmperson.impl.gl.context

import com.calmperson.api.gl.context.OnRenderGlContext

internal class OnRenderGlContextImpl : OnRenderGlContext {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override val handle: Long

    constructor() {
        handle = create()
    }

    override fun destroy() {
        destroy(handle)
    }

    override suspend fun initialize() {
        initialize(handle)
    }

    override suspend fun setSurface(surface: Any) {
        setSurface(handle, surface)
    }

    override suspend fun eglSwapBuffers() {
        eglSwapBuffers(handle)
    }

    override suspend fun makeContextCurrent() {
        makeContextCurrent(handle)
    }

    private external fun initialize(handle: Long)
    private external fun setSurface(handle: Long, surface: Any)
    private external fun eglSwapBuffers(handle: Long)
    private external fun makeContextCurrent(handle: Long)
    private external fun create(): Long
    private external fun destroy(handle: Long)
}