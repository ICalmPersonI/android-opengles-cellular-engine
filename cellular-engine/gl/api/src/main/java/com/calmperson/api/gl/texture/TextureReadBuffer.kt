package com.calmperson.api.gl.texture

import com.calmperson.api.gl.GlObject

interface TextureReadBuffer : GlObject {
    /**
     * bind PBO
     * glReadPixels → PBO
     * create fence
     * unbind PBO
     *
     *
     * bind PBO
     * if (fence is complete)
     *     map
     *     read
     *     unmap
     * unbind PBO
     */

    val width: Int
    val height: Int
    val format: Texture.Format

    suspend fun unbind()
    suspend fun map(): Long
    suspend fun unmap()
    suspend fun read()
    suspend fun write()
}