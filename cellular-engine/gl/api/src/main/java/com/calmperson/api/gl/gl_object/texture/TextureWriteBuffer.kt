package com.calmperson.api.gl.gl_object.texture

import com.calmperson.uint8_buffer.api.Uint8Buffer

interface TextureWriteBuffer {

    val width: Int
    val height: Int
    val format: Texture.Format

    fun bind()
    fun unbind()
    fun map(uint8Buffer: Uint8Buffer)
    fun map(byteArray: ByteArray)
    fun unmap()
    fun write()
    fun destroy()
}