package com.calmperson.api.gl.gl_object.frame_buffer_object

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.Bindable
import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.api.gl.gl_object.fence.Fence

/**
 * Represents an OpenGL Framebuffer Object (FBO) used for offscreen rendering.
 *
 * FBOs allow rendering directly into textures instead of the default
 * framebuffer (screen).
 *
 * **Usage notes:**
 *  - Only one texture can be attached to an FBO attachment point at a time.
 *  - The FBO must be bound before performing rendering or operations like `copy`.
 *
 * @see [Bindable]
 */
interface FrameBufferObject : Bindable {
    /**
     * Attaches the given [Texture] to this [FrameBufferObject].
     *
     * Note: Only one texture can be attached at a time. Attaching a new texture
     * replaces any previously attached texture.
     *
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [FrameBufferObject] is bound before invoking this method.
     *
     * @see [Texture]
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun attachTexture(texture: Texture)
    /**
     * Attaches the given [Texture] to this [FrameBufferObject] at the specific attachment [index].
     *
     * Note: Only one texture can be attached at a time. Attaching a new texture
     * replaces any previously attached texture.
     *
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [FrameBufferObject] is bound before invoking this method.
     *
     * @param index The attachment index to attach this texture to.
     *
     * @see [Texture]
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun attachTexture(texture: Texture, index: Int)
    /**
     * Sets the current number of active texture attachments for the fragment shader to render into.
     * @param number The number of active texture attachments, in the range 0..number.
     */
    fun setActiveTextureAttachments(number: Int)
    /**
     * Schedules a copy of a rectangular region from a source texture into the texture currently attached to this [FrameBufferObject].
     *
     * Example:
     * ```
     * texture1.bind()
     * fbo.attachTexture(texture1)
     *
     * texture2.bind()
     * copy(0, 0, 0, 0, texture2.width, texture2.height) // glCopyTexSubImage2D
     * ```
     * In this example, the GPU copies the specified region from the texture attached to the FBO (texture1) into the bound texture (texture2).
     *
     * **Warning:** Parameters that exceed the bounds of either texture may result in undefined behavior.
     * The [FrameBufferObject] does not retain any information about the destination texture,
     * so only the attached (source) texture can be checked for bounds; the destination texture is not verified.
     *
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [FrameBufferObject] is bound before invoking this method.
     *
     * **glCopyTexSubImage2D and [Fence] Synchronization**:
     * `glCopyTexSubImage2D` performs the copy entirely on the GPU. A [Fence] created
     * immediately after the call will only become signaled
     * (GL_SYNC_GPU_COMMANDS_COMPLETE) once the GPU has fully completed the copy
     * and the destination texture is updated. This allows reliable tracking of
     * the operation's completion and safe use of the texture in subsequent
     * rendering or read operations.
     *
     * @param srcOffsetX X coordinate of the source texture region.
     * @param srcOffsetY Y coordinate of the source texture region.
     * @param dstOffsetX X coordinate of the destination region in the attached texture.
     * @param dstOffsetY Y coordinate of the destination region in the attached texture.
     * @param width Width of the region to copy.
     * @param height Height of the region to copy.
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun copy(srcOffsetX: Int, srcOffsetY: Int, dstOffsetX: Int, dstOffsetY: Int, width: Int, height: Int)
    /**
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun destroy()
}