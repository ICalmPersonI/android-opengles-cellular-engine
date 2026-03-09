package com.calmperson.api.gl.gl_object.frame_buffer_object

import com.calmperson.api.gl.gl_object.texture.Texture

interface FrameBufferObject {

    fun bind()
    fun attachTexture(texture: Texture)
    fun copy(srcX: Int, srcY: Int, dstX: Int, dstY: Int, width: Int, height: Int)
    fun destroy()
}