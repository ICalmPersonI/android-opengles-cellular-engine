package com.calmperson.impl.gl.gl_object.geometry

import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.impl.gl.NativeObject


internal class FullscreenQuadImpl : NativeObject(), FullscreenQuad {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }


    override fun bind() {
        if (!isInitialized()) {
            super.initialize(create())
        }
        bind(getHandle())
    }

    override fun draw() {
        draw(getHandle())
    }

    override fun destroy() {
        onDestroy { handle ->
            destroy(handle)
        }
    }

    private external fun create(): Long
    private external fun bind(handle: Long)
    private external fun draw(handle: Long)
    private external fun destroy(handle: Long)
}