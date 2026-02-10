package com.calmperson.render.native_ops.impl

import com.calmperson.render.native_ops.api.TextBuilder


class TextBuilderImpl : TextBuilder {

    companion object {
        init {
            System.loadLibrary("render_native_ops")
        }
    }

    override fun build(str: String): TextBuilder.TextBuffer {
        return TextBuilder.TextBuffer(buildText(str))
    }

    override fun delete(buffer: TextBuilder.TextBuffer) {
        delete(buffer.ptr)
    }

    external fun buildText(str: String): Long
    external fun delete(prt: Long)

}