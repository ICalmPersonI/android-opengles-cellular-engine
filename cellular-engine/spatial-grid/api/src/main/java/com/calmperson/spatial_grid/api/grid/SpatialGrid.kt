package com.calmperson.spatial_grid.api.grid

import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.texture.Texture
import kotlinx.coroutines.withContext

public abstract class SpatialGrid {

    public companion object {
        public const val CHUNK_SIZE = 256
    }

    public val widthInChunks: Int
    public val heightInChunks: Int

    public val totalWidth: Int
    public val totalHeight: Int

    protected val glContextExecutor: OffRenderGlContextExecutor
    protected var texture: Texture


    public constructor(
        widthInChunks: Int, heightInChunks: Int,
        glContextExecutor: OffRenderGlContextExecutor,
        textureFactory: suspend (Int, Int) -> Texture
    ) {
        this.widthInChunks = widthInChunks
        this.heightInChunks = heightInChunks
        this.totalWidth = widthInChunks * CHUNK_SIZE
        this.totalHeight = heightInChunks * CHUNK_SIZE

        val maxTextureSize: Int = glContextExecutor.runBlockingResult {
            Gl3.getMaxTextureSize()
        }
        if (totalWidth > maxTextureSize || totalHeight > maxTextureSize) {
            throw IllegalArgumentException("Cannot initialize texture: width or height is greater than MAX_TEXTURE_SIZE ($maxTextureSize).")
        }

        this.glContextExecutor = glContextExecutor
        this.texture = glContextExecutor.runBlockingResult {
            textureFactory.invoke(totalWidth, totalHeight)
        }
    }

    suspend fun bindSrcTexture(): Unit = withContext(glContextExecutor.dispatcher) {
        texture.bind()
    }

    fun getSrcTextureHandle(): Long {
        return texture.handle
    }

    public fun dispose() {
        texture.destroy()
    }
}