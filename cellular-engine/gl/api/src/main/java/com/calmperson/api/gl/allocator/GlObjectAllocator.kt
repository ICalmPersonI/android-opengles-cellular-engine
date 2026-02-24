package com.calmperson.api.gl.allocator

import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.fence.Fence
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.geomenty.FullscreenQuad
import com.calmperson.api.gl.geomenty.RectFrame
import com.calmperson.api.gl.geomenty.UnitQuad
import com.calmperson.api.gl.texture.TextureReadBuffer
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.api.gl.texture.Texture
import com.calmperson.api.gl.texture.TextureWriteBuffer

interface GlObjectAllocator {
    fun createFence(): Fence

    fun createTexture(width: Int, height: Int, internalFormat: Texture.InternalFormat, format: Texture.Format): Texture
    fun createTextureWriteBuffer(width: Int, height: Int, format: Texture.Format): TextureWriteBuffer
    fun createTextureReadBuffer(width: Int, height: Int, format: Texture.Format): TextureReadBuffer
    fun createShaderProgram(vertexShader: String, fragmentShader: String): ShaderProgram
    fun createFrameBufferObject(): FrameBufferObject
    fun createFullScreenQuad(): FullscreenQuad
    fun createUnitQuad(): UnitQuad
    fun createRectFrame(): RectFrame
    fun getGl3Object(): Gl3
}