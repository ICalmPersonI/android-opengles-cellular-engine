package com.calmperson.api.gl.gl_object.factory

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
import com.calmperson.api.gl.gl_object.Bindable
import com.calmperson.api.gl.gl_object.NonBindable
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope

/**
 * Factory for GL object wrappers. Wrappers can be created from any thread.
 *
 * Objects implementing [Bindable] are GL wrappers with lazy initialization.
 * They may be created from any thread, while the actual GL object is created
 * on the first [Bindable.bind] call. The [Bindable.bind] method must only be invoked within
 * [OffRenderGlContextScope] or [OnRenderGlContextScope].
 *
 * Objects implementing [NonBindable] are also wrappers, but without lazy
 * initialization. They must be created strictly within
 * [OffRenderGlContextScope] or [OnRenderGlContextScope].
 *
 * If an object implements neither [Bindable] nor [NonBindable], it is treated
 * as a static object and the factory simply returns a reference to it.
 *
 * @see Bindable
 * @see NonBindable
 * @see OnRenderGlContextScope
 * @see OffRenderGlContextScope
 */
interface GlObjectFactory {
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