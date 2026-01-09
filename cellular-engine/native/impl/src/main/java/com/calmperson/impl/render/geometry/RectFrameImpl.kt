package com.calmperson.impl.render.geometry

import com.calmperson.api.render.geomenty.RectFrame

class RectFrameImpl : RectFrame {

    companion object {
        init {
            System.loadLibrary("native_impl")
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