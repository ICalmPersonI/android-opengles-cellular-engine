package com.calmperson.api.core.spatial_grid

public interface SpatialGrid {
    public val width: Int
    public val height: Int

    public suspend fun bindSrcTexture()
    public fun getSrcTextureHandle(): Long
}