package com.calmperson.impl.gl.gl_object.texture

import com.calmperson.api.gl.gl_object.texture.TextureReadBuffer
import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.impl.gl.NativeObject
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl

internal class TextureReadBufferImpl(
    override val width: Int,
    override val height: Int,
    override val format: Texture.Format
) : NativeObject(), TextureReadBuffer {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override fun bind() {
        if (!isInitialized()) {
            super.initialize(create(width, height, format.id))
        }
        bind(getHandle())
    }

    override fun unbind() {
        unbind(getHandle())
    }

    override fun map(): Uint8Buffer {
        return map(getHandle())
    }

    override fun unmap() {
        unmap(getHandle())
    }

    override fun read() {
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