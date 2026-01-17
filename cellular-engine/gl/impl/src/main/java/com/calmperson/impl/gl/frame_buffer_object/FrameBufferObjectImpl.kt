package com.calmperson.impl.gl.frame_buffer_object

import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.assertInitialized
import java.nio.ByteBuffer

class FrameBufferObjectImpl : FrameBufferObject {

    companion object {
        init {
            System.loadLibrary("gl")
        }
        private val TAG = FrameBufferObjectImpl::class.simpleName
    }

    override val handle: Long
        get() = _handle

    private var _handle: Long = -1L

    override suspend fun bind() {
        if (_handle == -1L) {
            _handle = create()
        }
        bind(handle)
    }

    override suspend fun attachTexture(textureHandle: Long) {
        assertInitialized<FrameBufferObject>()
        attachTexture(handle, textureHandle)
    }

    override suspend fun read(): ByteBuffer {
        assertInitialized<FrameBufferObject>()
        return read(handle)
    }

    override suspend fun fill(value: Byte) {
        assertInitialized<FrameBufferObject>()
        fill(handle, value)
    }

    override suspend fun destroy() {
        assertInitialized<FrameBufferObject>()
        destroy(handle)
    }

    private external fun create(): Long
    private external fun bind(handle: Long)
    private external fun attachTexture(handle: Long, textureHandle: Long)
    private external fun read(handle: Long): ByteBuffer
    private external fun fill(handle: Long, value: Byte)
    private external fun destroy(handle: Long)
}