package com.calmperson.spatial_grid.api

interface SpatialGridBounds {
    val centerTileX: Int; val centerTileY: Int
    val minTileX: Int; val minTileY: Int; val maxTileX: Int; val maxTileY: Int
    val heightInTiles: Int; val widthInTiles: Int
}