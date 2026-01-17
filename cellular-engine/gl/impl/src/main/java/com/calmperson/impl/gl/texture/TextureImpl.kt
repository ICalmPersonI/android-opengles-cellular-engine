package com.calmperson.impl.gl.texture

import com.calmperson.api.gl.assertInitialized
import com.calmperson.api.gl.texture.Texture
import com.calmperson.impl.gl.Gl3Impl
import java.nio.ByteBuffer

public class TextureImpl(
    private val width: Int,
    private val height: Int
) : Texture {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override val handle: Long
        get() = _handle

    private var _handle: Long = -1L

    override suspend fun bind() {
        if (_handle == -1L) {
            val maxTextureSize: Int = Gl3Impl.getMaxTextureSize()
            if (width > maxTextureSize || height > maxTextureSize) {
                throw IllegalArgumentException("Cannot initialize texture: width or height is greater than MAX_TEXTURE_SIZE ($maxTextureSize).")
            }
            _handle = create(width, height)
        }
        bind(handle)
    }

    override suspend fun write(startX: Int, startY: Int, width: Int, height: Int, buffer: ByteBuffer) {
        assertInitialized<Texture>()
        write(handle, startX, startY, width, height, buffer)
    }

    override suspend fun write(x: Int, y: Int, value: Byte) {
        assertInitialized<Texture>()
        writeValue(handle, x, y, value)
    }

    override suspend fun destroy() {
        assertInitialized<Texture>()
        destroy(handle)
    }

    private external fun create(width: Int, height: Int): Long
    private external fun bind(handle: Long)
    private external fun write(handle: Long, startX: Int, startY: Int, width: Int, height: Int, buffer: ByteBuffer)
    private external fun writeValue(handle: Long, x: Int, y: Int, value: Byte)
    private external fun destroy(handle: Long)
}