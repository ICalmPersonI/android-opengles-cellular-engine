package com.calmperson.impl.gl.context

import com.calmperson.impl.gl.NativeObjectImpl
import com.calmperson.api.gl.context.OnRenderGlContext

internal class OnRenderGlContextImpl : NativeObjectImpl, OnRenderGlContext {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    constructor() {
        this.handle = create()
        assertCreation()
    }

    override suspend fun initialize() {
        assertUseAfterFree()
        initialize(handle)
    }

    override suspend fun setSurface(surface: Any) {
        assertUseAfterFree()
        setSurface(handle, surface)
    }

    override suspend fun eglSwapBuffers() {
        assertUseAfterFree()
        eglSwapBuffers(handle)
    }

    override suspend fun makeContextCurrent() {
        assertUseAfterFree()
        makeContextCurrent(handle)
    }

    override fun destroy() {
        assertUseAfterFree()
        destroy(handle)
        handle = 0L
    }

    private external fun initialize(handle: Long)
    private external fun setSurface(handle: Long, surface: Any)
    private external fun eglSwapBuffers(handle: Long)
    private external fun makeContextCurrent(handle: Long)
    private external fun create(): Long
    private external fun destroy(handle: Long)
}