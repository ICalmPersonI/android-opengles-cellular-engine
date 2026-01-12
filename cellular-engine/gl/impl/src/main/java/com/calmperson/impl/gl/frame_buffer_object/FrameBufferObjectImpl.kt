package com.calmperson.impl.gl.frame_buffer_object

import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import java.nio.ByteBuffer

class FrameBufferObjectImpl : FrameBufferObject {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override val handle: Long

    constructor() {
        this.handle = create()
    }

    override fun bind() {
        bind(handle)
    }

    override fun attachTexture(textureHandle: Long) {
        attachTexture(handle, textureHandle)
    }

    override fun read(): ByteBuffer {
        return read(handle)
    }

    override fun fill(value: Byte) {
        fill(handle, value)
    }

    override fun destroy() {
        destroy(handle)
    }

    private external fun create(): Long
    private external fun bind(handle: Long)
    private external fun attachTexture(handle: Long, textureHandle: Long)
    private external fun read(handle: Long): ByteBuffer
    private external fun fill(handle: Long, value: Byte)
    private external fun destroy(handle: Long)
}