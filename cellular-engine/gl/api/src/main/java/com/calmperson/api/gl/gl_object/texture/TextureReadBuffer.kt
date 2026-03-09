package com.calmperson.api.gl.gl_object.texture

import com.calmperson.uint8_buffer.api.Uint8Buffer

interface TextureReadBuffer {

    val width: Int
    val height: Int
    val format: Texture.Format

    fun bind()
    fun unbind()
    fun map(): Uint8Buffer
    fun unmap()
    fun read()
    fun destroy()
}