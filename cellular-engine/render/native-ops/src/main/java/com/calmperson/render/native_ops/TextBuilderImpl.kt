package com.calmperson.render.native_ops

import com.calmperson.render.api.TextBuilder

class TextBuilderImpl : TextBuilder {

    companion object {
        init {
            System.loadLibrary("render_native_ops")
        }
    }

    external override fun build(str: String): Long
    external override fun delete(textBufferPtr: Long)

}