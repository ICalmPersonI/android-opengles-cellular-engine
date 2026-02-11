package com.calmperson.impl.gl.context

import com.calmperson.api.gl.context.OffRenderGlContext
import com.calmperson.api.gl.context.OnRenderGlContext

internal class OffRenderGlContextImpl : OffRenderGlContext {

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

    override suspend fun initialize(onRenderGlContext: OnRenderGlContext) {
        initialize(handle, onRenderGlContext.handle)
    }

    override suspend fun makeContextCurrent() {
        makeContextCurrent(handle)
    }

    private external fun initialize(handle: Long, onRenderGlContextHandle: Long)
    private external fun makeContextCurrent(handle: Long)
    private external fun create(): Long
    private external fun destroy(handle: Long)
}