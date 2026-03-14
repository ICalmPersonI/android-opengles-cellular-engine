package com.calmperson.api.gl.gl_object.texture

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.Bindable
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.api.gl.gl_object.fence.Fence
import java.nio.ByteBuffer

interface Texture : Bindable {

    enum class InternalFormat(val id: Int) {
        GL_R8UI(0), GL_RGBA8UI(1)
    }

    enum class Format(val id: Int) {
        GL_RED_INTEGER(0), GL_RGBA_INTEGER(1)
    }

    val width: Int
    val height: Int
    val format: Format
    val internalFormat: InternalFormat

    /**
     * Lazily initializes and binds the [Texture] object to the specified texture unit index.
     *
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @param index The texture unit index to bind this texture to.
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun bind(index: Int)
    /**
     * Writes data into the texture.
     *
     * The texture should be bound before calling this method.
     * The write occurs asynchronously on the GPU. The texture's contents
     * are updated once the GPU processes this command, typically before the next time the texture is sampled in a draw call.
     *
     * For full control over texture updates, consider using [TextureWriteBuffer] with [OffRenderProcessor].
     *
     * This method must only be called within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [Texture] is bound before calling this method.
     *
     * **Note:** glTexSubImage2D uploads data from CPU memory. A [Fence] created after
     * glTexSubImage2D does not always guarantee that the GPU texture has been
     * fully updated, as some drivers may stage or defer the upload internally.
     *
     * @param xOffset X coordinate of the texture region.
     * @param yOffset Y coordinate of the texture region.
     * @param width Width of the region to write.
     * @param height Height of the region to write.
     * @param buffer Data buffer to write; its length should equal `width * height`.
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     * @see [Uint8Buffer]
     * @see [TextureWriteBuffer]
     * @see [OffRenderProcessor]
     */
    fun write(xOffset: Int, yOffset: Int, width: Int, height: Int, buffer: Uint8Buffer)
    /**
     * Writes data into the texture.
     *
     * The texture should be bound before calling this method.
     * The write occurs asynchronously on the GPU. The texture's contents
     * are updated once the GPU processes this command, typically before the next time the texture is sampled in a draw call.
     *
     * For full control over texture updates, consider using [TextureWriteBuffer] with [OffRenderProcessor].
     *
     * This method must only be called within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [Texture] is bound before calling this method.
     *
     * **Note:** glTexSubImage2D uploads data from CPU memory. A [Fence] created after
     * glTexSubImage2D does not always guarantee that the GPU texture has been
     * fully updated, as some drivers may stage or defer the upload internally.
     *
     * @param xOffset X coordinate of the texture region.
     * @param yOffset Y coordinate of the texture region.
     * @param width Width of the region to write.
     * @param height Height of the region to write.
     * @param buffer Data buffer to write; its length should equal `width * height`.
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     * @see [TextureWriteBuffer]
     * @see [OffRenderProcessor]
     */
    fun write(xOffset: Int, yOffset: Int, width: Int, height: Int, buffer: ByteBuffer)
    /**
     * Writes data into the texture.
     *
     * The texture should be bound before calling this method.
     * The write occurs asynchronously on the GPU. The texture's contents
     * are updated once the GPU processes this command, typically before the next time the texture is sampled in a draw call.
     *
     * For full control over texture updates, consider using [TextureWriteBuffer] with [OffRenderProcessor].
     *
     * This method must only be called within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [Texture] is bound before calling this method.
     *
     * **Note:** glTexSubImage2D uploads data from CPU memory. A [Fence] created after
     * glTexSubImage2D does not always guarantee that the GPU texture has been
     * fully updated, as some drivers may stage or defer the upload internally.
     *
     * @param xOffset X coordinate of the texture region.
     * @param yOffset Y coordinate of the texture region.
     * @param width Width of the region to write.
     * @param height Height of the region to write.
     * @param arr Data buffer to write; its length should equal `width * height`.
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     * @see [TextureWriteBuffer]
     * @see [OffRenderProcessor]
     */
    fun write(xOffset: Int, yOffset: Int, width: Int, height: Int, arr: ByteArray)
    /**
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun destroy()
}