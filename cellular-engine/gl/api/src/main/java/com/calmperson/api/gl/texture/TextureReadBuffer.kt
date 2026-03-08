package com.calmperson.api.gl.texture

import com.calmperson.api.gl.GlObject
import com.calmperson.uint8_buffer.api.Uint8Buffer

interface TextureReadBuffer : GlObject {

    val width: Int
    val height: Int
    val format: Texture.Format

    fun unbind()
    fun map(): Uint8Buffer
    fun unmap()
    fun read()
}