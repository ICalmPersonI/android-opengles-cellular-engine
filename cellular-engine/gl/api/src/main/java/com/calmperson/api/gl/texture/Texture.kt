package com.calmperson.api.gl.texture

import com.calmperson.api.gl.GlObject
import com.calmperson.uint8_buffer.api.Uint8Buffer
import java.nio.ByteBuffer

interface Texture : GlObject {

    enum class InternalFormat(val id: Int) {
        GL_R8UI(0), GL_RGBA8UI(1)
    }

    enum class Format(val id: Int) {
        GL_RED_INTEGER(0), GL_RGBA_INTEGER(1)
    }

    val width: Int
    val height: Int
    val format: Format
    val internalFormat: InternalFormat

    suspend fun bind(index: Int)
    suspend fun write(startX: Int, startY: Int, width: Int, height: Int, buffer: Uint8Buffer)
    suspend fun write(startX: Int, startY: Int, width: Int, height: Int, buffer: ByteBuffer)
    suspend fun write(startX: Int, startY: Int, width: Int, height: Int, arr: ByteArray)
    suspend fun write(x: Int, y: Int, value: Byte)
}