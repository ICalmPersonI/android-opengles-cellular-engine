package com.calmperson.api.gl.frame_buffer_object

import com.calmperson.api.gl.GlObject
import com.calmperson.api.gl.texture.Texture

interface FrameBufferObject : GlObject {
    suspend fun attachTexture(texture: Texture)
    suspend fun copy(srcX: Int, srcY: Int, dstX: Int, dstY: Int, width: Int, height: Int)
}