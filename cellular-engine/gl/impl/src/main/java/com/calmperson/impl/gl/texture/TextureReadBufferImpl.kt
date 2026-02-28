package com.calmperson.impl.gl.texture

import com.calmperson.api.gl.texture.TextureReadBuffer
import com.calmperson.api.gl.texture.Texture
import com.calmperson.impl.gl.NativeObjectImpl
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl

internal class TextureReadBufferImpl(
    override val width: Int,
    override val height: Int,
    override val format: Texture.Format
) : NativeObjectImpl(), TextureReadBuffer {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override suspend fun bind() {
        if (handle == 0L) {
            this.handle = create(width, height, format.id)
            assertCreation()
        }
        bind(handle)
    }

    override suspend fun unbind() {
        assertUseAfterFree()
        unbind(handle)
    }

    override suspend fun map(): Uint8Buffer {
        assertUseAfterFree()
        return map(handle)
    }

    override suspend fun unmap() {
        assertUseAfterFree()
        unmap(handle)
    }

    override suspend fun read() {
        assertUseAfterFree()
        read(handle)
    }

    override fun destroy() {
        assertUseAfterFree()
        destroy(handle)
        handle = 0L
    }

    private external fun create(width: Int, height: Int, format: Int): Long
    private external fun bind(handle: Long)
    private external fun unbind(handle: Long)
    private external fun map(handle: Long): Uint8BufferImpl
    private external fun unmap(handle: Long)
    private external fun read(handle: Long)
    private external fun destroy(handle: Long)

}