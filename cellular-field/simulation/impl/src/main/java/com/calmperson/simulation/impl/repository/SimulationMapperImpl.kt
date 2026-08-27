package com.calmperson.simulation.impl.repository

import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.api.data.SimulationMapper
import com.calmperson.simulation.api.data.SimulationEntity
import com.calmperson.simulation.impl.SimulationImpl
import com.calmperson.spatial_grid.api.SpatialGridContent
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class SimulationMapperImpl : SimulationMapper {

    @OptIn(ExperimentalUuidApi::class)
    override fun toSimulation(entity: SimulationEntity): Simulation {
        return with(entity) {
            SimulationImpl(
                id = id,
                name = name,
                width = width,
                height = height,
                initialFieldContent = SpatialGridContent.valueOf(initFieldContent),
                initPositionX = initPositionX,
                initPositionY = initPositionY,
                ruleId = Uuid.parse(ruleUUID)
            )
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    override fun toEntity(simulation: Simulation): SimulationEntity {
        return with(simulation) {
            SimulationEntity(
                id = id,
                name = name,
                width = width,
                height = height,
                initFieldContent = initialFieldContent.toString(),
                initPositionX = initPositionX,
                initPositionY = initPositionY,
                ruleUUID = ruleId.toString()
            )
        }
    }

}