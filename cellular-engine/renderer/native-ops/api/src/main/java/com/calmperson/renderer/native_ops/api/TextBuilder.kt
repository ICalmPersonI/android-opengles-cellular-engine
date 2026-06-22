package com.calmperson.renderer.native_ops.api

import com.calmperson.uint8_buffer.api.Uint8Buffer

interface TextBuilder {

    companion object {
        const val CHAR_HEIGHT = 16
        const val CHAR_WIDTH = 16
    }

    fun build(str: String): Uint8Buffer
}