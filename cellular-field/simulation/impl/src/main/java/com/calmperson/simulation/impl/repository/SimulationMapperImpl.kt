package com.calmperson.simulation.impl.repository

import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.api.data.SimulationMapper
import com.calmperson.simulation.api.data.SimulationEntity
import com.calmperson.simulation.impl.SimulationImpl
import com.calmperson.spatial_grid.api.SpatialGridContent
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTableFactory
import java.nio.ByteBuffer
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class SimulationMapperImpl(
    private val cellStateColorTableFactory: CellStateColorTableFactory
) : SimulationMapper {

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
                cellStateColorTable = cellStateColorTableFactory.create(cellStateColorTableArray.toIntArray()),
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
                cellStateColorTableArray = cellStateColorTable.getAsArgb().toByteArray(),
                ruleUUID = ruleId.toString()
            )
        }
    }

    private fun IntArray.toByteArray(): ByteArray {
        val buffer = ByteBuffer.allocate(this.size * 4)
        buffer.asIntBuffer().put(this)
        return buffer.array()
    }

    private fun ByteArray.toIntArray(): IntArray {
        val buffer = ByteBuffer.wrap(this)
        val intArray = IntArray(this.size / 4)
        buffer.asIntBuffer().get(intArray)
        return intArray
    }

}