package com.calmperson.simulation.impl

import com.calmperson.simulation.api.Simulation
import com.calmperson.spatial_grid.api.SpatialGridContent
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class SimulationImpl(
    override val id: Long,
    override val name: String,
    override val width: Int,
    override val height: Int,
    override val initialFieldContent: SpatialGridContent,
    override val initPositionX: Int,
    override val initPositionY: Int,
    override val ruleId: Uuid
) : Simulation {

    override fun copy(
        name: String,
        initialFieldContent: SpatialGridContent,
        ruleId: Uuid
    ): Simulation = SimulationImpl(
        id = id,
        name = name,
        width = width,
        height = height,
        initialFieldContent = initialFieldContent,
        initPositionX = initPositionX,
        initPositionY = initPositionY,
        ruleId = ruleId
    )

}
