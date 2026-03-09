package com.calmperson.impl.gl.gl_object.context

import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.impl.gl.NativeObject

internal class OnRenderGlContextImpl : NativeObject, OnRenderGlContext {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    constructor() {
        super.initialize(create())
    }

    override fun initialize() {
        initializeContext(getHandle())
    }

    override fun setSurface(surface: Any) {
        setSurface(getHandle(), surface)
    }

    override fun eglSwapBuffers() {
        eglSwapBuffers(getHandle())
    }

    override fun makeContextCurrent() {
        makeContextCurrent(getHandle())
    }

    override fun destroy() {
        onDestroy { handle ->
            destroy(handle)
        }
    }

    private external fun initializeContext(handle: Long)
    private external fun setSurface(handle: Long, surface: Any)
    private external fun eglSwapBuffers(handle: Long)
    private external fun makeContextCurrent(handle: Long)
    private external fun create(): Long
    private external fun destroy(handle: Long)
}