package com.calmperson.impl.gl.fake_gl_object_factory

import com.calmperson.api.gl.gl_object.factory.GlObjectFactory
import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.fence.Fence
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.gl_object.geomenty.RectFrame
import com.calmperson.api.gl.gl_object.geomenty.UnitQuad
import com.calmperson.api.gl.gl_object.shader_program.ShaderProgram
import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.api.gl.gl_object.texture.TextureReadBuffer
import com.calmperson.api.gl.gl_object.texture.TextureWriteBuffer
import com.calmperson.uint8_buffer.api.Uint8Buffer
import java.nio.ByteBuffer

class FakeGlObjectFactory(
    private val createFence: () -> Fence = {
        object : Fence {
            override fun isComplete(timeout: Long): Boolean = true
            override fun destroy() {}
        }
    },
    private val createTexture: (width: Int, height: Int, format: Texture.Format, internalFormat: Texture.InternalFormat) -> Texture = { width, height, format, internalFormat ->
        object : Texture {
            override val width: Int = width
            override val height: Int = height
            override val format: Texture.Format = format
            override val internalFormat: Texture.InternalFormat = internalFormat

            override fun bind() {}
            override fun bind(index: Int) {}
            override fun write(xOffset: Int, yOffset: Int, width: Int, height: Int, buffer: Uint8Buffer) {}
            override fun write(xOffset: Int, yOffset: Int, width: Int, height: Int, buffer: ByteBuffer) {}
            override fun write(xOffset: Int, yOffset: Int, width: Int, height: Int, arr: ByteArray) {}
            override fun destroy() {}
        }
    },
    private val createTextureWriteBuffer: (width: Int, height: Int, format: Texture.Format) -> TextureWriteBuffer = { width, height, format ->
        object : TextureWriteBuffer {
            override val width: Int = width
            override val height: Int = height
            override val format: Texture.Format = format

            override fun bind() {}
            override fun unbind() {}
            override fun map(uint8Buffer: Uint8Buffer) {}
            override fun map(byteArray: ByteArray) {}
            override fun unmap() {}
            override fun write() {}
            override fun destroy() {}
        }
    },
    private val createTextureReadBuffer: (width: Int, height: Int, format: Texture.Format) -> TextureReadBuffer = { width, height, format ->
        object : TextureReadBuffer {
            override val width: Int = width
            override val height: Int = height
            override val format: Texture.Format = format

            override fun bind() {}
            override fun unbind() {}
            override fun map(): Uint8Buffer = object : Uint8Buffer {
                override fun toByteArray(): ByteArray = byteArrayOf()
                override fun destroy() {}
                override fun dispose() {}
            }
            override fun unmap() {}
            override fun read() {}
            override fun destroy() {}
        }
    },
    private val createShaderProgram: (vertexShader: String, fragmentShader: String) -> ShaderProgram = { _, _ ->
        object : ShaderProgram {
            override fun bind() {}
            override fun setUniform1i(key: String, v1: Int) {}
            override fun setUniform2i(key: String, v1: Int, v2: Int) {}
            override fun setUniform1ui(key: String, v1: Int) {}
            override fun setUniform1f(key: String, v1: Float) {}
            override fun setUniform2f(key: String, v1: Float, v2: Float) {}
            override fun setUniform4f(key: String, v1: Float, v2: Float, v3: Float, v4: Float) {}
            override fun setUniformProjectMat(key: String, camera: OrthographicCamera) {}
            override fun destroy() {}
        }
    },
    private val createFrameBufferObject: () -> FrameBufferObject = {
        object : FrameBufferObject {
            override fun bind() {}
            override fun attachTexture(texture: Texture) {}
            override fun attachTexture(texture: Texture, index: Int) { }
            override fun setActiveTextureAttachments(number: Int) {}
            override fun copy(srcOffsetX: Int, srcOffsetY: Int, dstOffsetX: Int, dstOffsetY: Int, width: Int, height: Int) {}
            override fun destroy() {}
        }
    },
    private val createFullScreenQuad: () -> FullscreenQuad = {
        object : FullscreenQuad {
            override fun bind() {}
            override fun draw() {}
            override fun destroy() {}
        }
    },
    private val createUnitQuad: () -> UnitQuad = {
        object : UnitQuad {
            override fun bind() {}
            override fun draw() {}
            override fun destroy() {}
        }
    },
    private val createRectFrame: () -> RectFrame = {
        object : RectFrame {
            override fun bind() {}
            override fun draw() {}
            override fun destroy() {}
        }
    },
    private val getGl3Object: () -> Gl3 = {
        object : Gl3 {
            override fun glViewport(x: Float, y: Float, width: Float, height: Float) {}
            override fun getMaxTextureSize(): Int = 1024
            override fun glClear() {}
        }
    }

) : GlObjectFactory {

    override fun createFence(): Fence = createFence.invoke()

    override fun createTexture(
        width: Int, height: Int, internalFormat: Texture.InternalFormat, format: Texture.Format
    ): Texture = createTexture.invoke(height, width ,format, internalFormat)

    override fun createTextureWriteBuffer(
        width: Int, height: Int, format: Texture.Format
    ): TextureWriteBuffer = createTextureWriteBuffer.invoke(width, height, format)

    override fun createTextureReadBuffer(
        width: Int, height: Int, format: Texture.Format
    ): TextureReadBuffer = createTextureReadBuffer.invoke(width, height, format)

    override fun createShaderProgram(
        vertexShader: String, fragmentShader: String
    ): ShaderProgram = createShaderProgram.invoke(vertexShader, fragmentShader)

    override fun createFrameBufferObject(): FrameBufferObject = createFrameBufferObject.invoke()

    override fun createFullScreenQuad(): FullscreenQuad = createFullScreenQuad.invoke()

    override fun createUnitQuad(): UnitQuad = createUnitQuad.invoke()

    override fun createRectFrame(): RectFrame = createRectFrame.invoke()

    override fun getGl3Object(): Gl3 = getGl3Object.invoke()

}