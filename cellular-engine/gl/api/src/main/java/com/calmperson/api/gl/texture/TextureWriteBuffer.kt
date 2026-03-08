package com.calmperson.api.gl.texture

import com.calmperson.api.gl.GlObject
import com.calmperson.uint8_buffer.api.Uint8Buffer

interface TextureWriteBuffer : GlObject {

    val width: Int
    val height: Int
    val format: Texture.Format

    fun unbind()
    fun map(uint8Buffer: Uint8Buffer)
    fun map(byteArray: ByteArray)
    fun unmap()
    fun write()
}