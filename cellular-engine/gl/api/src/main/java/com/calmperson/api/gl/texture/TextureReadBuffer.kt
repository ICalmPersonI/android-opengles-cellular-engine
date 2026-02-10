package com.calmperson.api.gl.texture

import com.calmperson.api.gl.GlObject

interface TextureReadBuffer : GlObject {

    class TextureReadBufferData(val ptr: Long)

    val width: Int
    val height: Int
    val format: Texture.Format

    suspend fun unbind()
    suspend fun map(): TextureReadBufferData
    suspend fun unmap()
    suspend fun read()
    suspend fun write()
}