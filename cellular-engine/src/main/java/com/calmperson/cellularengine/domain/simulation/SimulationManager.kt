package com.calmperson.cellularengine.domain.simulation

import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2
import com.calmperson.cellularengine.domain.simulation.lookuptable.MutableSimulationLookupTable
import com.calmperson.cellularengine.domain.simulation.lookuptable.SimulationLookupTable
import com.calmperson.cellularengine.domain.simulation.model.SimulationBounds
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

        val simulationBounds = SimulationBounds(simulation.id).also {
            it.calculateChunkBounds(centerWorldX, centerWorldY, width.toDouble(), height.toDouble())
        }
        lookupTable.modifier.put(simulationBounds)
        lookupTable.update()
    }

    public fun get(id: Short): Simulation? {
        return simulationRepository.get(id)
    }

    public fun move(id: Short, centerWorldX: Int, centerWorldY: Int) {
        simulationRepository.get(id)?.let {

            lookupTable.modifier.get(it.id).apply {
                calculateChunkBounds(
                    centerWorldX, centerWorldY,
                    it.width.toDouble(), it.height.toDouble()
                )
            }
            lookupTable.update()

        }

    }

    private fun SimulationBounds.calculateChunkBounds(
        centerWorldX: Int, centerWorldY: Int,
        width: Double, height: Double
    ) {
        val centerChunkX = centerWorldX shr CHUNK_SIZE_LOG_2
        val centerChunkY = centerWorldY shr CHUNK_SIZE_LOG_2

        val chunkWidth = ceil(width / CHUNK_SIZE).toInt()
        val chunkHeight = ceil(height / CHUNK_SIZE).toInt()

        val startChunk = centerChunkX - (chunkWidth / 2)
        val endChunk   = startChunk + chunkWidth - 1

        val bottomChunk = centerChunkY - (chunkHeight / 2)
        val topChunk    = bottomChunk + chunkHeight - 1

        this.centerChunkX = centerChunkX
        this.centerChunkY = centerChunkY
        this.startChunk = startChunk
        this.topChunk = topChunk
        this.endChunk = endChunk
        this.bottomChunk = bottomChunk
    }

}
