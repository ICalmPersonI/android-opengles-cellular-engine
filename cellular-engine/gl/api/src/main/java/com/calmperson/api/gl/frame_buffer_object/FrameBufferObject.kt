package com.calmperson.api.gl.frame_buffer_object

import com.calmperson.api.gl.GlObject
import java.nio.ByteBuffer

interface FrameBufferObject : GlObject {
    suspend fun attachTexture(textureHandle: Long)
    suspend fun read(): ByteBuffer
    suspend fun fill(value: Byte)
}