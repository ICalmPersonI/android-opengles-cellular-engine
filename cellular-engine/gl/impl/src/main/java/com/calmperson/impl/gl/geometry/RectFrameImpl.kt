package com.calmperson.impl.gl.geometry

import com.calmperson.api.gl.assertInitialized
import com.calmperson.api.gl.geomenty.RectFrame

internal class RectFrameImpl : RectFrame {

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
        assertInitialized<RectFrame>()
        draw(handle)
    }

    override suspend fun destroy() {
        assertInitialized<RectFrame>()
        destroy(handle)
    }

    private external fun bind(handle: Long)
    private external fun draw(handle: Long)
    private external fun create(): Long
    private external fun destroy(handle: Long)

}