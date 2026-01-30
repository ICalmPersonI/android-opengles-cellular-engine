package com.calmperson.api.gl.frame_buffer_object

import com.calmperson.api.gl.GlObject
import java.nio.IntBuffer

interface FrameBufferObject : GlObject {

    enum class Type(val id: Int) {
        GL_UNSIGNED_INT(0)
    }

    enum class Format(val id: Int) {
        GL_RED_INTEGER(0), GL_RGBA_INTEGER(1)
    }

    suspend fun attachTexture(textureHandle: Long)
    suspend fun read(xOffest: Int, yOffset: Int, width: Int, height: Int, format: Format, type: Type, buffer: IntBuffer)
    suspend fun copy(srcX: Int, srcY: Int, dstX: Int, dstY: Int, width: Int, height: Int)
    suspend fun fill(value: Byte)
}