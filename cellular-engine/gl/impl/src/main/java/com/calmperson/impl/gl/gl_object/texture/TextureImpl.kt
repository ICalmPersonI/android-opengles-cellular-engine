package com.calmperson.impl.gl.gl_object.texture

import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.impl.gl.NativeObject
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl
import java.nio.ByteBuffer

internal class TextureImpl(
    override val width: Int,
    override val height: Int,
    override val internalFormat: Texture.InternalFormat,
    override val format: Texture.Format
) : NativeObject(), Texture {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override fun bind() {
        if (!isInitialized()) {
            super.initialize(create(width, height, internalFormat.id, format.id))
        }
        bind(getHandle())
    }

    override fun bind(index: Int) {
        if (!isInitialized()) {
            super.initialize(create(width, height, internalFormat.id, format.id))
        }
        bindIndex(getHandle(), index)
    }

    override fun write(xOffset: Int, yOffset: Int, width: Int, height: Int, buffer: Uint8Buffer) {
        assertType<Uint8BufferImpl>(buffer)
        write(getHandle(), xOffset, yOffset, width, height, (buffer as Uint8BufferImpl).getHandle())
    }

    override fun write(xOffset: Int, yOffset: Int, width: Int, height: Int, buffer: ByteBuffer) {
        writeByteBuffer(getHandle(), xOffset, yOffset, width, height, buffer)
    }

    override fun write(xOffset: Int, yOffset: Int, width: Int, height: Int, arr: ByteArray) {
        writeJavaArray(getHandle(), xOffset, yOffset, width, height, arr)
    }

    override fun destroy() {
        onDestroy { handle ->
            destroy(handle)
        }
    }

    private external fun create(width: Int, height: Int, internalFormat: Int, format: Int): Long
    private external fun bind(handle: Long)
    private external fun bindIndex(handle: Long, index: Int)
    private external fun write(handle: Long, xOffset: Int, yOffset: Int, width: Int, height: Int, bufferPtr: Long)
    private external fun writeByteBuffer(handle: Long, xOffset: Int, yOffset: Int, width: Int, height: Int, buffer: ByteBuffer)
    private external fun writeJavaArray(handle: Long, xOffset: Int, yOffset: Int, width: Int, height: Int, arr: ByteArray)
    private external fun destroy(handle: Long)
}