package com.calmperson.impl.gl.texture

import com.calmperson.api.gl.texture.Texture
import com.calmperson.impl.gl.Gl3Impl
import com.calmperson.impl.gl.NativeObjectImpl
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl
import java.nio.ByteBuffer

internal class TextureImpl(
    override val width: Int,
    override val height: Int,
    override val internalFormat: Texture.InternalFormat,
    override val format: Texture.Format
) : NativeObjectImpl(), Texture {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override suspend fun bind() {
        if (!isInitialized()) {
            val maxTextureSize: Int = Gl3Impl.getMaxTextureSize()
            if (width > maxTextureSize || height > maxTextureSize) {
                throw IllegalArgumentException("Cannot initialize texture: width or height is greater than MAX_TEXTURE_SIZE ($maxTextureSize).")
            }
            val handle = create(width, height, internalFormat.id, format.id)
            setHandle(handle)
        }
        bind(getHandle())
    }

    override suspend fun bind(index: Int) {
        if (!isInitialized()) {
            val maxTextureSize: Int = Gl3Impl.getMaxTextureSize()
            if (width > maxTextureSize || height > maxTextureSize) {
                throw IllegalArgumentException("Cannot initialize texture: width or height is greater than MAX_TEXTURE_SIZE ($maxTextureSize).")
            }
            val handle = create(width, height, internalFormat.id, format.id)
            setHandle(handle)
        }
        bindIndex(getHandle(), index)
    }

    override suspend fun write(startX: Int, startY: Int, width: Int, height: Int, buffer: Uint8Buffer) {
        assertUseAfterFree()
        assertType<Uint8BufferImpl>(buffer)
        write(getHandle(), startX, startY, width, height, (buffer as Uint8BufferImpl).getHandle())
    }

    override suspend fun write(startX: Int, startY: Int, width: Int, height: Int, buffer: ByteBuffer) {
        assertUseAfterFree()
        writeByteBuffer(getHandle(), startX, startY, width, height, buffer)
    }

    override suspend fun write(startX: Int, startY: Int, width: Int, height: Int, arr: ByteArray) {
        assertUseAfterFree()
        writeJavaArray(getHandle(), startX, startY, width, height, arr)
    }

    override fun destroy() {
        onDestroy { handle ->
            destroy(handle)
        }
    }

    private external fun create(width: Int, height: Int, internalFormat: Int, format: Int): Long
    private external fun bind(handle: Long)
    private external fun bindIndex(handle: Long, index: Int)
    private external fun write(handle: Long, startX: Int, startY: Int, width: Int, height: Int, bufferPtr: Long)
    private external fun writeByteBuffer(handle: Long, startX: Int, startY: Int, width: Int, height: Int, buffer: ByteBuffer)
    private external fun writeJavaArray(handle: Long, startX: Int, startY: Int, width: Int, height: Int, arr: ByteArray)
    private external fun destroy(handle: Long)
}