package com.calmperson.simulation.api

import com.calmperson.spatial_grid.api.SpatialGridContent
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface Simulation {
    val id: Long
    val name: String
    val width: Int
    val height: Int

    val ruleId: Uuid

    val initialFieldContent: SpatialGridContent
    val initPositionX: Int
    val initPositionY: Int

    val cellStateColorTable: CellStateColorTable

    fun copy(
        name: String,
        initialFieldContent: SpatialGridContent,
        ruleId: Uuid,
        cellStateColorTable: CellStateColorTable,
    ): Simulation

}