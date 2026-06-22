package com.calmperson.renderer.native_ops.impl

import com.calmperson.renderer.native_ops.api.TextBuilder
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl


object TextBuilderImpl : TextBuilder {

    init {
        System.loadLibrary("render_native_ops")
    }

    override fun build(str: String): Uint8Buffer {
        return buildText(str)
    }

    external fun buildText(str: String): Uint8BufferImpl

}