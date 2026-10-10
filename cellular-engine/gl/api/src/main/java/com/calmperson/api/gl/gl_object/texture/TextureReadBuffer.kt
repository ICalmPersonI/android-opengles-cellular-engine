package com.calmperson.api.gl.gl_object.texture

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.Bindable
import com.calmperson.api.gl.gl_object.fence.Fence

/**
 * A wrapper around a Pixel Buffer Object (PBO) configured for read operations.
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
     * Maps the PBO memory for reading data.
     * This method must only be called after the GPU transfer has completed
     *
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     * @see Fence
     */
    fun map(size: Int)
    /**
     * Reads the specified range of bytes from the mapped PBO memory.
     *
     * @param offset The offset in the PBO memory.
     * @param len The number of bytes to read.
     * @return The read byte array.
     */
    fun read(offset: Int, len: Int): ByteArray
    /**
     * Unmaps the previously mapped PBO memory.
     *
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun unmap()
    /**
     * Reads pixel data from the currently bound texture into the mapped PBO memory.
     *
     * @param xOffset The horizontal offset of the texture region to read.
     * @param yOffset The vertical offset of the texture region to read.
     * @param width The width of the texture region to read, in pixels.
     * @param height The height of the texture region to read, in pixels.
     * @param offset The byte offset in the PBO memory where the pixel data will be stored.
     *
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun append(xOffset: Int, yOffset: Int, width: Int, height: Int, offset: Int)

}