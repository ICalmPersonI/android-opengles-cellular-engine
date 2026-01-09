package com.calmperson.impl.render.open_gl

import com.calmperson.api.render.open_gl.OpenGlContext

class OpenGlContextImpl : OpenGlContext {

    companion object {
        init {
            System.loadLibrary("native_impl")
        }
    }

    override val handle: Long

    constructor() {
        this.handle = create()
    }

    override fun initialize() {
        initialize(handle)
    }

    override fun setSurface(surface: Any) {
        setSurface(handle, surface)
    }

    override fun eglSwapBuffers() {
        eglSwapBuffers(handle)
    }

    override fun destroy() {
        destroy(handle)
    }

    private external fun initialize(handle: Long)
    private external fun setSurface(handle: Long, surface: Any)
    private external fun eglSwapBuffers(handle: Long)
    private external fun create(): Long
    private external fun destroy(handle: Long)
}