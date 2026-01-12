package com.calmperson.impl.gl.geometry

import com.calmperson.api.gl.geomenty.FullscreenQuad


class FullscreenQuadImpl : FullscreenQuad {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override val handle: Long

    constructor() {
        this.handle = create()
    }

    override fun bind() {
        bind(handle)
    }

    override fun draw() {
        draw(handle)
    }

    override fun destroy() {
        destroy(handle)
    }

    private external fun create(): Long
    private external fun bind(handle: Long)
    private external fun draw(handle: Long)
    private external fun destroy(handle: Long)
}