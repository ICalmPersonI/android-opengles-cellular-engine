package com.calmperson.simulation.impl

import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.api.SimulationFactory
import com.calmperson.spatial_grid.api.SpatialGridContent
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class SimulationFactoryImpl : SimulationFactory {
    @OptIn(ExperimentalUuidApi::class)
    override suspend fun create(
        name: String,
        width: Int,
        height: Int,
        ruleId: Uuid,
        spatialGridContent: SpatialGridContent,
        initPositionX: Int,
        initPositionY: Int,
        cellStateColorTable: CellStateColorTable
    ): Simulation {
        val id = SimulationIdGenerator.generateId()

        return SimulationImpl(
            id = id,
            name = name,
            width = width,
            height = height,
            initialFieldContent = spatialGridContent,
            initPositionX = initPositionX,
            initPositionY = initPositionY,
            cellStateColorTable = cellStateColorTable,
            ruleId = ruleId
        )
    }
}