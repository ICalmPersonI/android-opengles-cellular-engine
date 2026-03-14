package com.calmperson.impl.gl.gl_object.frame_buffer_object

import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.impl.gl.NativeObject
import com.calmperson.impl.gl.gl_object.texture.TextureImpl

internal class FrameBufferObjectImpl : NativeObject(), FrameBufferObject {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override fun bind() {
        if (!isInitialized()) {
            super.initialize(create())
        }
        bind(getHandle())
    }

    override fun attachTexture(texture: Texture) {
        assertType<TextureImpl>(texture)
        attachTexture(getHandle(), (texture as TextureImpl).getHandle(), 0)
    }

    override fun attachTexture(texture: Texture, index: Int) {
        assertType<TextureImpl>(texture)
        attachTexture(getHandle(), (texture as TextureImpl).getHandle(), index)
    }

    override fun setActiveTextureAttachments(number: Int) {
        setActiveTextureAttachments(getHandle(), number)
    }

    override fun copy(srcOffsetX: Int, srcOffsetY: Int, dstOffsetX: Int, dstOffsetY: Int, width: Int, height: Int) {
        copy(getHandle(), srcOffsetX, srcOffsetY, dstOffsetX, dstOffsetY, width, height)
    }

    override fun destroy() {
        onDestroy { handle ->
            destroy(handle)
        }
    }

    private external fun create(): Long
    private external fun bind(handle: Long)
    private external fun attachTexture(handle: Long, textureHandle: Long, index: Int)
    private external fun setActiveTextureAttachments(handle: Long, number: Int)
    private external fun copy(handle: Long, srcX: Int, srcY: Int, dstX: Int, dstY: Int, width: Int, height: Int)
    private external fun destroy(handle: Long)
}