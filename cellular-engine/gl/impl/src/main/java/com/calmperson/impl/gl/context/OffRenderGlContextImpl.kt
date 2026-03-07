package com.calmperson.impl.gl.context

import com.calmperson.impl.gl.NativeObjectImpl
import com.calmperson.api.gl.context.OffRenderGlContext
import com.calmperson.api.gl.context.OnRenderGlContext

internal class OffRenderGlContextImpl : NativeObjectImpl, OffRenderGlContext {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    constructor() {
        val handle = create()
        setHandle(handle)
    }

    override suspend fun initialize(onRenderGlContext: OnRenderGlContext) {
        assertUseAfterFree()
        assertType<OnRenderGlContextImpl>(onRenderGlContext)
        initialize(getHandle(), (onRenderGlContext as OnRenderGlContextImpl).getHandle())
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

    private external fun initialize(handle: Long, onRenderGlContextHandle: Long)
    private external fun makeContextCurrent(handle: Long)
    private external fun create(): Long
    private external fun destroy(handle: Long)
}