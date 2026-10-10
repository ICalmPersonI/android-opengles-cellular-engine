package com.calmperson.impl.gl.gl_object.texture

import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.api.gl.gl_object.texture.TextureWriteBuffer
import com.calmperson.impl.gl.NativeObject

internal class TextureWriteBufferImpl(
    override val width: Int,
    override val height: Int,
    override val format: Texture.Format
) : NativeObject(), TextureWriteBuffer {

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
        map(getHandle(), size)
    }

    override fun append(offset: Int, len: Int, bytes: ByteArray) {
        append(getHandle(), offset, len, bytes)
    }

    override fun unmap() {
        unmap(getHandle())
    }

    override fun write(xOffset: Int, yOffset: Int, width: Int, height: Int, offset: Int) {
        write(getHandle(), xOffset, yOffset, width, height, offset)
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
    private external fun append(handle: Long, offset: Int, len: Int, bytes: ByteArray)
    private external fun unmap(handle: Long)
    private external fun write(handle: Long, xOffset: Int, yOffset: Int, width: Int, height: Int, offset: Int)
    private external fun destroy(handle: Long)

}