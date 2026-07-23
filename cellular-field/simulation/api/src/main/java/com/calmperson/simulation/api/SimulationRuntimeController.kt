package com.calmperson.simulation.api

import com.calmperson.layout.api.SpatialGridBounds
import com.calmperson.simulation.api.statistics.CellStateStats
import com.calmperson.spatial_grid.api.SpatialGridContent
import com.calmperson.spatial_grid.api.SpatialGridInstance
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable
import com.calmperson.spatial_grid.api.tile.TileSize

interface SimulationRuntimeController {
    suspend fun stepForward(id: Long, tileSize: TileSize)
    suspend fun start(id: Long, tileSize: TileSize)
    suspend fun stop(id: Long)
    suspend fun isActive(id: Long): Boolean
    suspend fun sync(simulations: List<Simulation>)
    suspend fun move(id: Long, x: Int, y: Int)
    suspend fun isExist(id: Long): Boolean
    suspend fun getAt(x: Int, y: Int): SpatialGridInstance?
    suspend fun putCells(x: Int, y: Int, cellStateId: UByte, radius: Int)
    suspend fun applyInputBuffer(id: Long)
    suspend fun requestSimulationFieldStats(id: Long): List<CellStateStats>
    suspend fun fillWith(id: Long, spatialGridContent: SpatialGridContent)
    suspend fun getBounds(id: Long): SpatialGridBounds
    fun getCellStateColorTable(id: Long): CellStateColorTable
    suspend fun saveState(id: Long)
}