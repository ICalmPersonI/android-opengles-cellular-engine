package com.calmperson.api.gl.gl_object.texture

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.Bindable

/**
 * A wrapper around a Pixel Buffer Object (PBO) configured for texture write operations.
 */
interface TextureWriteBuffer : Bindable {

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
     * Maps the PBO memory for writing data.
     *
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun map(size: Int)
    /**
     * Writes the specified byte array into the mapped PBO memory.
     *
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun append(offset: Int, len: Int, bytes: ByteArray)
    /**
     * Unmaps the PBO memory after a previous [map] operation.
     *
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun unmap()
    /**
     * Writes the PBO contents to the currently bound texture.
     *
     * @param xOffset The horizontal offset in the texture.
     * @param yOffset The vertical offset in the texture.
     * @param width The width of the region to write.
     * @param height The height of the region to write.
     * @param offset The offset in the PBO memory.
     *
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun write(xOffset: Int, yOffset: Int, width: Int, height: Int, offset: Int)

}