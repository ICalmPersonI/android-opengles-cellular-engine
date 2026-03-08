package com.calmperson.api.gl.frame_buffer_object

import com.calmperson.api.gl.GlObject
import com.calmperson.api.gl.texture.Texture

interface FrameBufferObject : GlObject {
    fun attachTexture(texture: Texture)
    fun copy(srcX: Int, srcY: Int, dstX: Int, dstY: Int, width: Int, height: Int)
}