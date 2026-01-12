package com.calmperson.api.gl.frame_buffer_object

import com.calmperson.api.gl.NativeObject
import java.nio.ByteBuffer

interface FrameBufferObject : NativeObject {
    fun bind()
    fun attachTexture(textureHandle: Long)
    fun read(): ByteBuffer
    fun fill(value: Byte)
}