package com.calmperson.simulation.api

import com.calmperson.spatial_grid.api.tile.TileSize

interface SimulationRuntimeController {

    suspend fun start(id: Long, tileSize: TileSize)
    suspend fun stop(id: Long)
    suspend fun isActive(id: Long): Boolean
}