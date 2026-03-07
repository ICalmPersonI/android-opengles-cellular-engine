package com.calmperson.impl.gl.geometry

import com.calmperson.api.gl.geomenty.RectFrame
import com.calmperson.impl.gl.NativeObjectImpl

internal class RectFrameImpl : NativeObjectImpl(), RectFrame {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override suspend fun bind() {
        if (!isInitialized()) {
            val handle = create()
            setHandle(handle)
        }
        bind(getHandle())
    }

    override suspend fun draw() {
        assertUseAfterFree()
        draw(getHandle())
    }

    override fun destroy() {
        onDestroy { handle ->
            destroy(handle)
        }
    }

    private external fun bind(handle: Long)
    private external fun draw(handle: Long)
    private external fun create(): Long
    private external fun destroy(handle: Long)

}