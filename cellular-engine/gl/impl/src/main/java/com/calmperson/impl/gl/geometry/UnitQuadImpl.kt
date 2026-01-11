package com.calmperson.impl.gl.geometry

import com.calmperson.api.gl.geomenty.UnitQuad


class UnitQuadImpl : UnitQuad {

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

    override fun destroy() {
        destroy(handle)
    }

    private external fun bind(handle: Long)
    private external fun create(): Long
    private external fun destroy(handle: Long)

}