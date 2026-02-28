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
        if (handle == 0L) {
            val maxTextureSize: Int = Gl3Impl.getMaxTextureSize()
            if (width > maxTextureSize || height > maxTextureSize) {
                throw IllegalArgumentException("Cannot initialize texture: width or height is greater than MAX_TEXTURE_SIZE ($maxTextureSize).")
            }
            this.handle = create(width, height, internalFormat.id, format.id)
            assertCreation()
        }
        bind(handle)
    }

    override suspend fun bind(index: Int) {
        if (handle == 0L) {
            val maxTextureSize: Int = Gl3Impl.getMaxTextureSize()
            if (width > maxTextureSize || height > maxTextureSize) {
                throw IllegalArgumentException("Cannot initialize texture: width or height is greater than MAX_TEXTURE_SIZE ($maxTextureSize).")
            }
            this.handle = create(width, height, internalFormat.id, format.id)
            assertCreation()
        }
        bindIndex(handle, index)
    }

    override suspend fun write(startX: Int, startY: Int, width: Int, height: Int, buffer: Uint8Buffer) {
        assertUseAfterFree()
        assertType<Uint8BufferImpl>(buffer)
        write(handle, startX, startY, width, height, (buffer as Uint8BufferImpl).getHandle())
    }

    override suspend fun write(startX: Int, startY: Int, width: Int, height: Int, buffer: ByteBuffer) {
        assertUseAfterFree()
        writeByteBuffer(handle, startX, startY, width, height, buffer)
    }

    override suspend fun write(startX: Int, startY: Int, width: Int, height: Int, arr: ByteArray) {
        assertUseAfterFree()
        writeJavaArray(handle, startX, startY, width, height, arr)
    }

    override suspend fun write(x: Int, y: Int, value: Byte) {
        assertUseAfterFree()
        writeValue(handle, x, y, value)
    }

    override fun destroy() {
        assertUseAfterFree()
        destroy(handle)
        handle = 0L
    }

    private external fun create(width: Int, height: Int, internalFormat: Int, format: Int): Long
    private external fun bind(handle: Long)
    private external fun bindIndex(handle: Long, index: Int)
    private external fun write(handle: Long, startX: Int, startY: Int, width: Int, height: Int, bufferPtr: Long)
    private external fun writeByteBuffer(handle: Long, startX: Int, startY: Int, width: Int, height: Int, buffer: ByteBuffer)
    private external fun writeJavaArray(handle: Long, startX: Int, startY: Int, width: Int, height: Int, arr: ByteArray)
    private external fun writeValue(handle: Long, x: Int, y: Int, value: Byte)
    private external fun destroy(handle: Long)
}