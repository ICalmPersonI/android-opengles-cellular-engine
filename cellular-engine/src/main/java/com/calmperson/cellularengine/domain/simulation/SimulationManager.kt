package com.calmperson.cellularengine.domain.simulation

import com.calmperson.cellularengine.Constants
import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import com.calmperson.cellularengine.adapter.CoordinateAdapter.pack
import com.calmperson.cellularengine.domain.simulation.bounds.MutableSimulationBounds
import com.calmperson.cellularengine.domain.simulation.bounds.MutableSimulationBoundsLookup
import com.calmperson.cellularengine.domain.simulation.bounds.SimulationBoundsLookup
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer
import it.unimi.dsi.fastutil.objects.ObjectCollection
import kotlinx.coroutines.CoroutineScope
import kotlin.math.ceil


public class SimulationManager(
    private val simulationRepository: SimulationRepository,
    private val simulationTreeTripleBuffer: ThreadSafeTripleBuffer<SimulationBoundsLookup, MutableSimulationBoundsLookup>,
) {

    public fun create(
        centerWorldX: Int,
        centerWorldY: Int,
        width: Int,
        height: Int,
        scope: CoroutineScope,
    ) {
        val widthInChunks = ceil(width / CHUNK_SIZE.toDouble()).toInt()
        val heightInChunks = ceil(height / CHUNK_SIZE.toDouble()).toInt()

        val id = simulationRepository.getNextId()
        val simulation = Simulation(
            id,
            widthInChunks,
            heightInChunks,
            scope
        )
        simulationRepository.put(simulation)

        val bounds = MutableSimulationBounds.of(
            id,
            centerWorldX, centerWorldY,
            widthInChunks, heightInChunks
        )
        simulationTreeTripleBuffer.modifier.put(id, bounds)
        simulationTreeTripleBuffer.update()
    }

    public fun get(id: Short): Simulation? {
        return simulationRepository.get(id)
    }

    public fun getAll(): ObjectCollection<Simulation> {
        return simulationRepository.getAll()
    }

    public fun find(centerWorldX: Int, centerWorldY: Int): Short {
        val chunkX: Int = centerWorldX shr Constants.CHUNK_SIZE_LOG_2
        val chunkY: Int = centerWorldY shr Constants.CHUNK_SIZE_LOG_2
        val key = pack(chunkX, chunkY)
        return simulationTreeTripleBuffer.getActiveBuffer().getBounds(key)?.simulationId ?: -1
    }

    public fun update(
        id: Short, centerWorldX: Int, centerWorldY: Int,
    ): Unit? = simulationRepository.get(id)?.let { simulation ->
        simulationTreeTripleBuffer.modifier.edit(
            simulation.id,
            centerWorldX, centerWorldY,
            simulation.gridWidth, simulation.gridHeight
        )
        simulationTreeTripleBuffer.update()
    }

}
