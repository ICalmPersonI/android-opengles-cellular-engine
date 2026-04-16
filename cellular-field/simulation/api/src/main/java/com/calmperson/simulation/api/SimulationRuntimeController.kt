package com.calmperson.simulation.api

import com.calmperson.layout.api.SpatialGridBounds
import com.calmperson.spatial_grid.api.InitialContent
import com.calmperson.spatial_grid.api.SpatialGridInstance
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable
import com.calmperson.spatial_grid.api.tile.TileSize

interface SimulationRuntimeController {
    suspend fun start(simId: Long, tileSize: TileSize)
    suspend fun stop(simId: Long)
    suspend fun isActive(simId: Long): Boolean
    suspend fun create(
        id: Long,
        x: Int, y: Int,
        w: Int, h: Int,
        initialContent: InitialContent
    )
    suspend fun move(id: Long, x: Int, y: Int)
    suspend fun isExist(id: Long): Boolean
    suspend fun getAt(x: Int, y: Int): SpatialGridInstance?
    suspend fun putCells(x: Int, y: Int, cellStateId: UByte, radius: Int)
    suspend fun applyInputBuffer(id: Long)
    suspend fun requestByteBuffer(id: Long): ByteArray?
    suspend fun getBounds(id: Long): SpatialGridBounds?
    fun getCellStateColorTable(id: Long): CellStateColorTable?
}