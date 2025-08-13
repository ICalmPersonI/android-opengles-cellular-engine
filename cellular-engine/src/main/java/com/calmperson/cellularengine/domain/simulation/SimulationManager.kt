package com.calmperson.cellularengine.domain.simulation

import com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2
import com.calmperson.cellularengine.adapter.CoordinateAdapter.pack
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import kotlinx.coroutines.CoroutineScope


public class SimulationManager(
    private val simulationRepository: SimulationRepository
) : SimulationManagerValueProvider {

    private val lookup = Long2ObjectOpenHashMap<Simulation>()

    public fun create(worldX: Int, worldY: Int, width: Int, height: Int, scope: CoroutineScope) {
        val chunkX = worldX shr CHUNK_SIZE_LOG_2
        val chunkY = worldY shr CHUNK_SIZE_LOG_2
        val id = simulationRepository.getNextId()
        val simulation = Simulation(id, chunkX, chunkY, width, height, scope)
        addIndicesToLookupTable(simulation)
        simulationRepository.put(simulation)
    }

    override fun get(id: Short): Simulation? {
        return simulationRepository.get(id)
    }

    override fun get(worldX: Int, worldY: Int): Simulation? {
        val chunkX = worldX shr CHUNK_SIZE_LOG_2
        val chunkY = worldY shr CHUNK_SIZE_LOG_2
        return lookup.get(pack(chunkX, chunkY))
    }

    override fun getByChunkCoords(chunkX: Int, chunkY: Int): Simulation? {
        return lookup.get(pack(chunkX, chunkY))
    }

    public fun remove(id: Short) {
        simulationRepository.remove(id)?.let { simulation ->
            for ((key, value) in lookup.long2ObjectEntrySet()) {
                if (value.id == simulation.id) {
                    lookup.remove(key)
                }
            }
        }
    }

    private fun addIndicesToLookupTable(simulation: Simulation) {
        val chunkX = simulation.chunkX
        val chunkY = simulation.chunkY
        for (dx in 0 until simulation.gridWidth) {
            for (dy in 0 until simulation.gridHeight) {
                lookup.put(pack(chunkX + dx, chunkY - dy), simulation)
            }
        }
    }

}
