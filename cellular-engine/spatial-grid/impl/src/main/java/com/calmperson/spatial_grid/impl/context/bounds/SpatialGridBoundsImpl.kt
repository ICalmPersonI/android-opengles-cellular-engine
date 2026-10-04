package com.calmperson.spatial_grid.impl.context.bounds

import com.calmperson.spatial_grid.api.SpatialGridBounds

class SpatialGridBoundsImpl : SpatialGridBounds {

    override val centerTileX: Int
    override val centerTileY: Int

    override val minTileX: Int
    override val minTileY: Int
    override val maxTileX: Int
    override val maxTileY: Int

    override val widthInTiles: Int
    override val heightInTiles: Int

    constructor(tileX: Int, tileY: Int, widthInTiles: Int, heightInTiles: Int) {
        val minX = tileX - (widthInTiles / 2)
        val minY = tileY - (heightInTiles / 2)
        val maxX = minX + widthInTiles - 1
        val maxY = minY + heightInTiles - 1

        this.centerTileX = (minX + maxX) / 2
        this.centerTileY = (minY + maxY) / 2

        this.minTileX = minX
        this.minTileY = minY
        this.maxTileX = maxX
        this.maxTileY = maxY

        this.widthInTiles = maxX - minX + 1
        this.heightInTiles = maxY - minY + 1
    }

}