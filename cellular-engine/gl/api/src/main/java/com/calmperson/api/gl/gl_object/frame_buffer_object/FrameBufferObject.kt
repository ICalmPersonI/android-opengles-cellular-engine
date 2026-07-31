package com.calmperson.api.gl.gl_object.frame_buffer_object

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.Bindable
import com.calmperson.api.gl.gl_object.texture.Texture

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
     * Attaches the given [Texture] to this [FrameBufferObject] at the specific attachment [index].
     *
     * Note: Only one texture can be attached to a given attachment [index] at a time.
     * Attaching a new texture to the same attachment [index] replaces the previously attached texture.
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
     * Detaches the [Texture] currently attached to this [FrameBufferObject] at the specified attachment [index].
     *
     * If no texture is attached at the given attachment point, this method has no effect.
     *
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [FrameBufferObject] is bound before invoking this method.
     *
     * @param index The attachment index from which to detach the texture.
     *
     * @see [Texture]
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun detachTexture(index: Int)

    /**
     * Sets the current number of active texture attachments for the fragment shader to render into.
     * @param number The number of active texture attachments, in the range 0..number.
     */
    fun setActiveTextureAttachments(number: Int)

}