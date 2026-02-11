package com.calmperson.impl.gl.frame_buffer_object

import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.assertInitialized
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject.Format
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject.Type
import java.nio.IntBuffer

internal class FrameBufferObjectImpl : FrameBufferObject {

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

    override suspend fun read(xOffest: Int, yOffset: Int, width: Int, height: Int, format: Format, type: Type, buffer: IntBuffer) {
        assertInitialized<FrameBufferObject>()
        return read(handle, xOffest, yOffset, width, height, format.id, type.id, buffer)
    }

    override suspend fun copy(srcX: Int, srcY: Int, dstX: Int, dstY: Int, width: Int, height: Int) {
        assertInitialized<FrameBufferObject>()
        copy(handle, srcX, srcY, dstX, dstY, width, height)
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
    private external fun read(handle: Long, xOffest: Int, yOffset: Int, width: Int, height: Int, format: Int, type: Int, buffer: IntBuffer)
    private external fun copy(handle: Long, srcX: Int, srcY: Int, dstX: Int, dstY: Int, width: Int, height: Int)
    private external fun fill(handle: Long, value: Byte)
    private external fun destroy(handle: Long)
}