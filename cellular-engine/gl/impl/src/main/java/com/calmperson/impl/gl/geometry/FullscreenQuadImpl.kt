package com.calmperson.impl.gl.geometry

import com.calmperson.api.gl.geomenty.FullscreenQuad
import com.calmperson.impl.gl.NativeObjectImpl


internal class FullscreenQuadImpl : NativeObjectImpl(), FullscreenQuad {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }


    override suspend fun bind() {
        if (handle == 0L) {
            this.handle = create()
            assertCreation()
        }
        bind(handle)
    }

    override suspend fun draw() {
        assertUseAfterFree()
        draw(handle)
    }

    override fun destroy() {
        assertUseAfterFree()
        destroy(handle)
        handle = 0L
    }

    private external fun create(): Long
    private external fun bind(handle: Long)
    private external fun draw(handle: Long)
    private external fun destroy(handle: Long)
}