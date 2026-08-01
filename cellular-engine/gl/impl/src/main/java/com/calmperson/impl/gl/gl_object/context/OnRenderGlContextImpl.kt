package com.calmperson.impl.gl.gl_object.context

import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.impl.gl.NativeObject

internal class OnRenderGlContextImpl : NativeObject(), OnRenderGlContext {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override fun initialize() {
        super.initialize(create())
        initializeContext(getHandle())
    }

    override fun attachSurface(surface: Any) {
        attachSurface(getHandle(), surface)
    }

    override fun detachSurface() {
        detachSurface(getHandle())
    }

    override fun eglSwapBuffers(): Boolean {
        return eglSwapBuffers(getHandle())
    }

    override fun destroy() {
        onDestroy { handle ->
            destroy(handle)
        }
    }

    private external fun initializeContext(handle: Long)
    private external fun attachSurface(handle: Long, surface: Any)
    private external fun detachSurface(handle: Long)
    private external fun eglSwapBuffers(handle: Long): Boolean
    private external fun create(): Long
    private external fun destroy(handle: Long)
}