package com.calmperson.impl.gl.frame_buffer_object

import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.texture.Texture
import com.calmperson.impl.gl.NativeObjectImpl
import com.calmperson.impl.gl.texture.TextureImpl

internal class FrameBufferObjectImpl : NativeObjectImpl(), FrameBufferObject {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override suspend fun bind() {
        if (!isInitialized()) {
            val handle = create()
            setHandle(handle)
        }
        bind(getHandle())
    }

    override suspend fun attachTexture(texture: Texture) {
        assertUseAfterFree()
        assertType<TextureImpl>(texture)
        attachTexture(getHandle(), (texture as TextureImpl).getHandle())
    }

    override suspend fun copy(srcX: Int, srcY: Int, dstX: Int, dstY: Int, width: Int, height: Int) {
        assertUseAfterFree()
        copy(getHandle(), srcX, srcY, dstX, dstY, width, height)
    }

    override fun destroy() {
        onDestroy { handle ->
            destroy(handle)
        }
    }

    private external fun create(): Long
    private external fun bind(handle: Long)
    private external fun attachTexture(handle: Long, textureHandle: Long)
    private external fun copy(handle: Long, srcX: Int, srcY: Int, dstX: Int, dstY: Int, width: Int, height: Int)
    private external fun destroy(handle: Long)
}