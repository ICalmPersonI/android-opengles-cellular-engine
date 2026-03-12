package com.calmperson.api.gl.gl_object.texture

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.Bindable
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.api.gl.gl_object.fence.Fence

/**
 * A wrapper around a Pixel Buffer Object (PBO) configured for read operations.
 *
 * Typical usage:
 * ```
 * val targetTexture = Texture()
 * frameBufferObject.attachTexture(targetTexture)
 *
 * textureReadBuffer.bind()
 * textureReadBuffer.read()
 * textureReadBuffer.unbind()
 * ```
 *
 * After issuing the read command, you must ensure that the GPU copy operation
 * has completed (e.g. using [Fence]).
 *
 * Once the transfer is complete, the buffer can be mapped:
 * ```
 * val buffer = textureReadBuffer.map() // returns Uint8Buffer
 * // process the data
 *
 * textureReadBuffer.unmap()
 * textureReadBuffer.unbind()
 *
 * buffer.dispose() // required to invalidate the wrapper
 * ```
 *
 * @see Fence
 * @see Uint8Buffer
 */
interface TextureReadBuffer : Bindable {

    val width: Int
    val height: Int
    val format: Texture.Format

    /**
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun unbind()
    /**
     * Maps the PBO memory and returns a view of the data.
     * This method must only be called after the GPU transfer has completed
     * (e.g. after waiting on a [Fence]).
     *
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     * @see [Fence]
     */
    fun map(): Uint8Buffer
    /**
     * Unmaps the previously mapped buffer.
     *
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun unmap()
    /**
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun read()
    /**
     * Initiates the GPU read operation into the underlying PBO.
     * The buffer must be bound before calling this method.
     *
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun destroy()
}