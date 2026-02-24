package com.calmperson.api.gl.texture

import com.calmperson.api.gl.GlObject
import com.calmperson.uint8_buffer.api.Uint8Buffer

interface TextureWriteBuffer : GlObject {

    val width: Int
    val height: Int
    val format: Texture.Format

    suspend fun unbind()
    suspend fun map(uint8Buffer: Uint8Buffer)
    suspend fun map(byteArray: ByteArray)
    suspend fun unmap()
    suspend fun write()
}