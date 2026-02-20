package com.calmperson.render.native_ops.impl

import com.calmperson.render.native_ops.api.TextBuilder
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl


class TextBuilderImpl : TextBuilder {

    companion object {
        init {
            System.loadLibrary("render_native_ops")
        }
    }

    override fun build(str: String): Uint8Buffer {
        return buildText(str)
    }

    external fun buildText(str: String): Uint8BufferImpl

}