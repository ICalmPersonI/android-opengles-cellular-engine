package com.calmperson.impl.gl.texture

import com.calmperson.api.gl.assertInitialized
import com.calmperson.api.gl.texture.TextureReadBuffer
import com.calmperson.api.gl.texture.Texture

internal class TextureReadBufferImpl(
    override val width: Int,
    override val height: Int,
    override val format: Texture.Format
) : TextureReadBuffer {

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
        assertInitialized<TextureReadBuffer>()
        unbind(handle)
    }

    override suspend fun map(): TextureReadBuffer.TextureReadBufferData {
        assertInitialized<TextureReadBuffer>()
        return TextureReadBuffer.TextureReadBufferData(map(handle))
    }

    override suspend fun unmap() {
        assertInitialized<TextureReadBuffer>()
        unmap(handle)
    }

    override suspend fun read() {
        assertInitialized<TextureReadBuffer>()
        read(handle)
    }

    override suspend fun write() {
        assertInitialized<TextureReadBuffer>()
        write(handle)
    }

    override suspend fun destroy() {
        assertInitialized<TextureReadBuffer>()
        destroy(handle)
    }

    private external fun create(width: Int, height: Int, format: Int): Long
    private external fun bind(handle: Long)
    private external fun unbind(handle: Long)
    private external fun map(handle: Long): Long
    private external fun unmap(handle: Long)
    private external fun read(handle: Long)
    private external fun write(handle: Long)
    private external fun destroy(handle: Long)

}