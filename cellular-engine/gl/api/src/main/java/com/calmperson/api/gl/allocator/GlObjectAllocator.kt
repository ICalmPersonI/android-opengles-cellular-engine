package com.calmperson.api.gl.allocator

import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.fence.Fence
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.geomenty.FullscreenQuad
import com.calmperson.api.gl.geomenty.RectFrame
import com.calmperson.api.gl.geomenty.UnitQuad
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.api.gl.text_builder.TextBuilder
import com.calmperson.api.gl.texture.Texture

interface GlObjectAllocator {
    fun createFence(): Fence

    fun createTexture(width: Int, height: Int, internalFormat: Texture.InternalFormat, format: Texture.Format): Texture
    fun createShaderProgram(vertexShader: String, fragmentShader: String): ShaderProgram
    fun createFrameBufferObject(): FrameBufferObject
    fun createFullScreenQuad(): FullscreenQuad
    fun createUnitQuad(): UnitQuad
    fun createRectFrame(): RectFrame
    fun getGl3Object(): Gl3
    fun createTextBuilder(): TextBuilder
}