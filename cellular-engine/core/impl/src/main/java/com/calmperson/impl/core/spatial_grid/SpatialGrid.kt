package com.calmperson.impl.core.spatial_grid

import com.calmperson.api.core.Constants.CHUNK_SIZE
import com.calmperson.api.core.spatial_grid.SpatialGrid
import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.texture.Texture
import kotlinx.coroutines.withContext

public abstract class SpatialGrid : SpatialGrid {

    public override val widthInChunks: Int
        get() = _widthInChunks
    public override val heightInChunks: Int
        get() = _heightInChunks

    private val _widthInChunks: Int
    private val _heightInChunks: Int

    public override val totalWidth: Int
        get() = _width
    public override val totalHeight: Int
        get() = _height

    private val _width: Int
    private val _height: Int

    protected val glContextExecutor: OffRenderGlContextExecutor
    protected var texture: Texture


    public constructor(
        widthInChunks: Int, heightInChunks: Int,
        glContextExecutor: OffRenderGlContextExecutor,
        textureFactory: suspend (Int, Int) -> Texture
    ) {
        this._widthInChunks = widthInChunks
        this._heightInChunks = heightInChunks
        this._width = widthInChunks * CHUNK_SIZE
        this._height = heightInChunks * CHUNK_SIZE

        val maxTextureSize: Int = glContextExecutor.runBlockingResult {
            Gl3.getMaxTextureSize()
        }
        if (_width > maxTextureSize || _height > maxTextureSize) {
            throw IllegalArgumentException("Cannot initialize texture: width or height is greater than MAX_TEXTURE_SIZE ($maxTextureSize).")
        }

        this.glContextExecutor = glContextExecutor
        this.texture = glContextExecutor.runBlockingResult {
            textureFactory.invoke(_width, _height)
        }
    }

    override suspend fun bindSrcTexture(): Unit = withContext(glContextExecutor.dispatcher) {
        texture.bind()
    }

    override fun getSrcTextureHandle(): Long {
        return texture.handle
    }

    public fun dispose() {
        texture.destroy()
    }
}