package com.calmperson.render.native_ops.api

interface TextBuilder {

    companion object {
        public const val CHAR_HEIGHT = 16
        public const val CHAR_WIDTH = 16
    }

    class TextBuffer(val ptr: Long)

    fun build(str: String): TextBuffer
    fun delete(buffer: TextBuffer)
}