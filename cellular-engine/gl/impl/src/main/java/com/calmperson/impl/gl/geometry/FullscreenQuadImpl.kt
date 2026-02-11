package com.calmperson.impl.gl.geometry

import com.calmperson.api.gl.assertInitialized
import com.calmperson.api.gl.geomenty.FullscreenQuad


internal class FullscreenQuadImpl : FullscreenQuad {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override val handle: Long
        get() = _handle

    private var _handle: Long = -1L

    override suspend fun bind() {
        if (_handle == -1L) {
            _handle = create()
        }
        bind(handle)
    }

    override suspend fun draw() {
        assertInitialized<FullscreenQuad>()
        draw(handle)
    }

    override suspend fun destroy() {
        assertInitialized<FullscreenQuad>()
        destroy(handle)
    }

    private external fun create(): Long
    private external fun bind(handle: Long)
    private external fun draw(handle: Long)
    private external fun destroy(handle: Long)
}