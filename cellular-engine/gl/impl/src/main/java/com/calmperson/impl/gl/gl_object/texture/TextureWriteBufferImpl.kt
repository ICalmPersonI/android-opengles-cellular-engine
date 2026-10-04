package com.calmperson.impl.gl.gl_object.texture

import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.api.gl.gl_object.texture.TextureWriteBuffer
import com.calmperson.impl.gl.NativeObject
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl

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

    override fun map(uint8Buffer: Uint8Buffer) {
        assertType<Uint8BufferImpl>(uint8Buffer)
        if (uint8Buffer.size != width * height) throw IllegalStateException()
        map(getHandle(), (uint8Buffer as Uint8BufferImpl).getHandle())
    }

    override fun map(byteArray: ByteArray) {
        if (byteArray.size != width * height) throw IllegalStateException()
        mapByteArray(getHandle(), byteArray)
    }

    override fun unmap() {
        unmap(getHandle())
    }

    override fun write() {
        write(getHandle())
    }

    override fun destroy() {
        onDestroy { handle ->
            destroy(handle)
        }
    }

    private external fun create(width: Int, height: Int, format: Int): Long
    private external fun bind(handle: Long)
    private external fun unbind(handle: Long)
    private external fun map(handle: Long, srcBufferHandle: Long)
    private external fun mapByteArray(handle: Long, byteArray: ByteArray)
    private external fun unmap(handle: Long)
    private external fun write(handle: Long)
    private external fun destroy(handle: Long)

}