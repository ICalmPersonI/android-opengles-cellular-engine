package com.calmperson.impl.core.spatial_grid

import com.calmperson.api.core.spatial_grid.SpatialGrid
import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.texture.Texture
import kotlinx.coroutines.withContext

public abstract class SpatialGrid : SpatialGrid {

    public override val width: Int
        get() = _width
    public override val height: Int
        get() = _height

    private val _width: Int
    private val _height: Int

    protected val glContextExecutor: OffRenderGlContextExecutor
    protected var texture: Texture


    public constructor(
        width: Int, height: Int,
        glContextExecutor: OffRenderGlContextExecutor,
        textureFactory: suspend (Int, Int) -> Texture
    ) {
        val maxTextureSize: Int = glContextExecutor.runBlockingResult {
            Gl3.getMaxTextureSize()
        }
        if (width > maxTextureSize || height > maxTextureSize) {
            throw IllegalArgumentException("Cannot initialize texture: width or height is greater than MAX_TEXTURE_SIZE ($maxTextureSize).")
        }
        this._width = width
        this._height = height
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