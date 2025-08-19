package com.calmperson.cellularengine.domain.simulation

import com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2
import com.calmperson.cellularengine.domain.simulation.lookuptable.MutableSimulationLookupTable
import com.calmperson.cellularengine.domain.simulation.lookuptable.SimulationLookupTable
import com.calmperson.cellularengine.domain.triplebuffer.TripleBuffer
import kotlinx.coroutines.CoroutineScope


public class SimulationManager(
    private val simulationRepository: SimulationRepository,
    private val lookupTable: TripleBuffer<SimulationLookupTable, MutableSimulationLookupTable>
) {

    public fun create(worldX: Int, worldY: Int, width: Int, height: Int, scope: CoroutineScope) {
        val chunkX = worldX shr CHUNK_SIZE_LOG_2
        val chunkY = worldY shr CHUNK_SIZE_LOG_2
        val id = simulationRepository.getNextId()
        val simulation = Simulation(id, chunkX, chunkY, width, height, scope)
        simulationRepository.put(simulation)

        lookupTable.modifier.put(
            simulation.id,
            SimulationBounds(
                simulation = simulation,
                startChunk = chunkX,
                topChunk = chunkY,
                endChunk = chunkX + simulation.gridWidth,
                bottomChunk = chunkY + simulation.gridHeight
            )
        )
        lookupTable.update()
    }

    public fun get(id: Short): Simulation? {
        return simulationRepository.get(id)
    }

    public fun move(id: Short, worldX: Int, worldY: Int) {
        simulationRepository.get(id)?.let {
            val chunkX = worldX shr CHUNK_SIZE_LOG_2
            val chunkY = worldY shr CHUNK_SIZE_LOG_2
            if (chunkX == it.chunkX && chunkY == it.chunkY) return@let

            lookupTable.modifier .edit(it.id, chunkX, chunkY)

            lookupTable.update()
        }

    }

}
