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
        if (!isInitialized()) {
            val handle = create(width, height, format.id)
            setHandle(handle)
        }
        bind(getHandle())
    }

    override suspend fun unbind() {
        assertUseAfterFree()
        unbind(getHandle())
    }

    override suspend fun map(): Uint8Buffer {
        assertUseAfterFree()
        return map(getHandle())
    }

    override suspend fun unmap() {
        assertUseAfterFree()
        unmap(getHandle())
    }

    override suspend fun read() {
        assertUseAfterFree()
        read(getHandle())
    }

    override fun destroy() {
        onDestroy { handle ->
            destroy(handle)
        }
    }

    private external fun create(width: Int, height: Int, format: Int): Long
    private external fun bind(handle: Long)
    private external fun unbind(handle: Long)
    private external fun map(handle: Long): Uint8BufferImpl
    private external fun unmap(handle: Long)
    private external fun read(handle: Long)
    private external fun destroy(handle: Long)

}