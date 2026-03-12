package com.calmperson.api.gl.gl_object.texture

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.Bindable
import com.calmperson.api.gl.gl_object.fence.Fence
import com.calmperson.uint8_buffer.api.Uint8Buffer

/**
 * A wrapper around a Pixel Buffer Object (PBO) configured for texture write operations.
 *
 * The PBO acts as a staging buffer used to asynchronously transfer data from CPU
 * memory to a GPU texture.
 *
 * Typical usage:
 * ```
 * val src = ByteArray(...)
 *
 * val targetTexture = Texture()
 * targetTexture.bind()
 *
 * textureWriteBuffer.bind()
 * textureWriteBuffer.map(src)
 * textureWriteBuffer.unmap()
 * textureWriteBuffer.write()
 * textureWriteBuffer.unbind()
 * ```
 *
 * After issuing the write command, the data transfer to the GPU may still be in
 * progress. You must ensure that the operation has completed before modifying or
 * reusing the source buffer or the target texture. This can be done using a [Fence].
 *
 * Until [Fence.isComplete] returns `true`, neither the source buffer (`src`)
 * nor the target texture should be modified or read. Doing so may result in
 * undefined behavior.
 *
 * @see Fence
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
     * Copies the provided CPU buffer into the mapped PBO memory.
     *
     * This method prepares the data for a subsequent GPU transfer.
     *
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun map(uint8Buffer: Uint8Buffer)
    /**
     * Copies the provided CPU buffer into the mapped PBO memory.
     *
     * This method prepares the data for a subsequent GPU transfer.
     *
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun map(byteArray: ByteArray)
    /**
     * Unmaps the PBO memory after a previous [map] operation.
     *
     * The buffer must be unmapped before issuing the write command.
     *
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun unmap()
    /**
     * Initiates the transfer of the PBO contents to the currently bound texture.
     *
     * The operation may execute asynchronously on the GPU.
     *
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun write()
    /**
     * This method must only be invoked within
     * [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun destroy()
}