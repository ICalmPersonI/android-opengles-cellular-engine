package com.calmperson.impl.gl.texture

import com.calmperson.api.gl.texture.Texture
import com.calmperson.api.gl.texture.TextureWriteBuffer
import com.calmperson.impl.gl.NativeObjectImpl
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl

internal class TextureWriteBufferImpl(
    override val width: Int,
    override val height: Int,
    override val format: Texture.Format
) : NativeObjectImpl(), TextureWriteBuffer {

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

    override suspend fun map(uint8Buffer: Uint8Buffer) {
        assertUseAfterFree()
        assertType<Uint8BufferImpl>(uint8Buffer)
        map(getHandle(), (uint8Buffer as Uint8BufferImpl).getHandle())
    }

    override suspend fun map(byteArray: ByteArray) {
        assertUseAfterFree()
        mapByteArray(getHandle(), byteArray)
    }

    override suspend fun unmap() {
        assertUseAfterFree()
        unmap(getHandle())
    }

    override suspend fun write() {
        assertUseAfterFree()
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