package com.calmperson.cellularengine.domain.simulation

import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import com.calmperson.cellularengine.domain.simulation.lookuptable.MutableSimulationLookupTable
import com.calmperson.cellularengine.domain.simulation.lookuptable.SimulationLookupTable
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.CoroutineScope
import kotlin.math.ceil


public class SimulationManager(
    private val simulationRepository: SimulationRepository,
    private val lookupTable: ThreadSafeTripleBuffer<SimulationLookupTable, MutableSimulationLookupTable>,
) {

    public fun create(centerWorldX: Int, centerWorldY: Int, width: Int, height: Int, scope: CoroutineScope) {
        val widthInChunks = ceil(width / CHUNK_SIZE.toDouble()).toInt()
        val heightInChunks = ceil(height /CHUNK_SIZE.toDouble()).toInt()

        val id = simulationRepository.getNextId()
        val simulation = Simulation(id, width, height, widthInChunks, heightInChunks, scope)
        simulationRepository.put(simulation)

        lookupTable.modifier.createAndPut(
            id,
            centerWorldX, centerWorldY,
            widthInChunks, heightInChunks
        )
        lookupTable.update()
    }

    public fun get(id: Short): Simulation? {
        return simulationRepository.get(id)
    }

    public fun move(id: Short, centerWorldX: Int, centerWorldY: Int) {
        simulationRepository.get(id)?.let { simulation ->
            if (lookupTable.modifier.getByChunk(centerWorldX, centerWorldY) != null) return@let

            val result = lookupTable.modifier.edit(
                simulation.id,
                centerWorldX, centerWorldY,
                simulation.widthInChunks, simulation.heightInChunks
            )

            if (result) lookupTable.update()

        }

    }

}
