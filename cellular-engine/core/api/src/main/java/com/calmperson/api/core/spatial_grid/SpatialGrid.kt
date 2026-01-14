package com.calmperson.api.core.spatial_grid

public interface SpatialGrid {
    public val widthInChunks: Int
    public val heightInChunks: Int

    public val totalWidth: Int
    public val totalHeight: Int

    public suspend fun bindSrcTexture()
    public fun getSrcTextureHandle(): Long
}