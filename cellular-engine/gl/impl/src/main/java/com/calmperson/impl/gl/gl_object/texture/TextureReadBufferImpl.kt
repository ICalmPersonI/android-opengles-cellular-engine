package com.calmperson.impl.gl.gl_object.texture

import com.calmperson.api.gl.gl_object.texture.TextureReadBuffer
import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.impl.gl.NativeObject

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

    override fun map(size: Int) {
        return map(getHandle(), size)
    }

    override fun read(offset: Int, len: Int): ByteArray {
        return read(getHandle(), offset, len)
    }

    override fun unmap() {
        unmap(getHandle())
    }

    override fun append(xOffset: Int, yOffset: Int, width: Int, height: Int, offset: Int) {
        append(getHandle(), xOffset, yOffset, width, height, offset)
    }

    override fun destroy() {
        onDestroy { handle ->
            destroy(handle)
        }
    }

    private external fun create(width: Int, height: Int, format: Int): Long
    private external fun bind(handle: Long)
    private external fun unbind(handle: Long)
    private external fun map(handle: Long, size: Int)
    private external fun read(handle: Long, offset: Int, len: Int): ByteArray
    private external fun unmap(handle: Long)
    private external fun append(handle: Long, xOffset: Int, yOffset: Int, width: Int, height: Int, offset: Int)
    private external fun destroy(handle: Long)

}