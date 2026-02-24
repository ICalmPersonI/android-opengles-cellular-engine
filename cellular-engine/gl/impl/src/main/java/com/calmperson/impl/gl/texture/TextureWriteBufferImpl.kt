package com.calmperson.impl.gl.texture

import com.calmperson.api.gl.assertInitialized
import com.calmperson.api.gl.texture.Texture
import com.calmperson.api.gl.texture.TextureWriteBuffer
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl

class TextureWriteBufferImpl(
    override val width: Int,
    override val height: Int,
    override val format: Texture.Format
) : TextureWriteBuffer {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override val handle: Long
        get() = _handle

    private var _handle: Long = -1

    override suspend fun bind() {
        if (_handle == -1L) {
            _handle = create(width, height, format.id)
        }
        bind(handle)
    }

    override suspend fun unbind() {
        assertInitialized<TextureWriteBuffer>()
        unbind(handle)
    }

    override suspend fun map(uint8Buffer: Uint8Buffer) {
        assertInitialized<TextureWriteBuffer>()
        if (uint8Buffer !is Uint8BufferImpl) return
        map(handle, uint8Buffer.handle)
    }

    override suspend fun map(byteArray: ByteArray) {
        assertInitialized<TextureWriteBuffer>()
        mapByteArray(handle, byteArray)
    }

    override suspend fun unmap() {
        assertInitialized<TextureWriteBuffer>()
        unmap(handle)
    }

    override suspend fun write() {
        assertInitialized<TextureWriteBuffer>()
        write(handle)
    }

    override suspend fun destroy() {
        assertInitialized<TextureWriteBuffer>()
        destroy(handle)
    }

    private external fun create(width: Int, height: Int, format: Int): Long
    private external fun bind(handle: Long)
    private external fun unbind(handle: Long)
    private external fun map(handle: Long, srcBufferHandle: Long)
    private external fun mapByteArray(handle: Long, byteArray: ByteArray)
    private external fun unmap(handle: Long)
    private external fun write(handle: Long)
    private external fun destroy(handle: Long)

}