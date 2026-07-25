package com.calmperson.simulation.api

import com.calmperson.spatial_grid.api.SpatialGridContent
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface SimulationFactory {
    @OptIn(ExperimentalUuidApi::class)
    suspend fun create(
        name: String,
        width: Int, height: Int,
        ruleId: Uuid,
        spatialGridContent: SpatialGridContent,
        initPositionX: Int,
        initPositionY: Int,
        cellStateColorTable: CellStateColorTable
    ): Simulation
}