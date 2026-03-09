package com.calmperson.impl.gl.gl_object.context

import com.calmperson.api.gl.gl_object.context.OffRenderGlContext
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.impl.gl.NativeObject

internal class OffRenderGlContextImpl : NativeObject, OffRenderGlContext {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    constructor() {
        super.initialize(create())
    }

    override fun initialize(onRenderGlContext: OnRenderGlContext) {
        assertType<OnRenderGlContextImpl>(onRenderGlContext)
        initialize(getHandle(), (onRenderGlContext as OnRenderGlContextImpl).getHandle())
    }

    override fun makeContextCurrent() {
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