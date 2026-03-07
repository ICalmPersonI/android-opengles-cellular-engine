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
        val handle = create()
        setHandle(handle)
    }

    override suspend fun initialize() {
        assertUseAfterFree()
        initialize(getHandle())
    }

    override suspend fun setSurface(surface: Any) {
        assertUseAfterFree()
        setSurface(getHandle(), surface)
    }

    override suspend fun eglSwapBuffers() {
        assertUseAfterFree()
        eglSwapBuffers(getHandle())
    }

    override suspend fun makeContextCurrent() {
        assertUseAfterFree()
        makeContextCurrent(getHandle())
    }

    override fun destroy() {
        onDestroy { handle ->
            destroy(handle)
        }
    }

    private external fun initialize(handle: Long)
    private external fun setSurface(handle: Long, surface: Any)
    private external fun eglSwapBuffers(handle: Long)
    private external fun makeContextCurrent(handle: Long)
    private external fun create(): Long
    private external fun destroy(handle: Long)
}