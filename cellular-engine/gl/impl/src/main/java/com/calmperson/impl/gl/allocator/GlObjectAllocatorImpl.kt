package com.calmperson.impl.gl.allocator

import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.gl_object.fence.Fence
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.gl_object.geomenty.RectFrame
import com.calmperson.api.gl.gl_object.geomenty.UnitQuad
import com.calmperson.api.gl.gl_object.texture.TextureReadBuffer
import com.calmperson.api.gl.gl_object.shader_program.ShaderProgram
import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.api.gl.gl_object.texture.TextureWriteBuffer
import com.calmperson.impl.gl.gl_object.Gl3Impl
import com.calmperson.impl.gl.gl_object.fence.FenceImpl
import com.calmperson.impl.gl.gl_object.frame_buffer_object.FrameBufferObjectImpl
import com.calmperson.impl.gl.gl_object.geometry.FullscreenQuadImpl
import com.calmperson.impl.gl.gl_object.geometry.RectFrameImpl
import com.calmperson.impl.gl.gl_object.geometry.UnitQuadImpl
import com.calmperson.impl.gl.gl_object.texture.TextureReadBufferImpl
import com.calmperson.impl.gl.gl_object.shader_program.ShaderProgramImpl
import com.calmperson.impl.gl.gl_object.texture.TextureImpl
import com.calmperson.impl.gl.gl_object.texture.TextureWriteBufferImpl

object GlObjectAllocatorImpl : GlObjectAllocator {

    override fun createFence(): Fence {
        return FenceImpl()
    }

    override fun createTexture(width: Int, height: Int, internalFormat: Texture.InternalFormat, format: Texture.Format): Texture  {
        return TextureImpl(width, height, internalFormat, format)
    }

    override fun createTextureWriteBuffer(width: Int, height: Int, format: Texture.Format): TextureWriteBuffer {
        return TextureWriteBufferImpl(width, height, format)
    }

    override fun createTextureReadBuffer(width: Int, height: Int, format: Texture.Format): TextureReadBuffer {
        return TextureReadBufferImpl(width, height, format)
    }
    
    override fun createShaderProgram(vertexShader: String, fragmentShader: String): ShaderProgram {
        return ShaderProgramImpl(vertexShader, fragmentShader)
    }
    
    override fun createFrameBufferObject(): FrameBufferObject {
        return FrameBufferObjectImpl()
    }
    
    override fun createFullScreenQuad(): FullscreenQuad {
        return FullscreenQuadImpl()
    }
    
    override fun createUnitQuad(): UnitQuad {
        return UnitQuadImpl()
    }
    
    override fun createRectFrame(): RectFrame {
        return RectFrameImpl()
    }
    
    override fun getGl3Object(): Gl3 {
        return Gl3Impl
    }
    
}