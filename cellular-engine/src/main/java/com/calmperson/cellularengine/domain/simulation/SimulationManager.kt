package com.calmperson.cellularengine.domain.simulation

import com.calmperson.cellularengine.Constants
import com.calmperson.cellularengine.domain.quadtree.MutableQuadtree
import com.calmperson.cellularengine.domain.quadtree.Quadtree
import com.calmperson.cellularengine.domain.simulation.bounds.MutableSimulationBounds
import com.calmperson.cellularengine.domain.simulation.bounds.SimulationBounds
import com.calmperson.cellularengine.domain.simulation.socket.SimulationSocketSide
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer
import it.unimi.dsi.fastutil.objects.ObjectCollection
import kotlinx.coroutines.CoroutineScope


public class SimulationManager(
    private val simulationRepository: SimulationRepository,
    private val simulationTreeTripleBuffer: ThreadSafeTripleBuffer<Quadtree<SimulationBounds>, MutableQuadtree<MutableSimulationBounds>>,
) {

    private var layer: Short = 0

    public fun create(
        centerWorldX: Int,
        centerWorldY: Int,
        width: Int,
        height: Int,
        scope: CoroutineScope,
    ) {
        val id = simulationRepository.getNextId()
        val simulation = Simulation(id, width, height, scope)
        simulationRepository.put(simulation)

        val bounds = MutableSimulationBounds.of(
            id,
            centerWorldX, centerWorldY,
            width, height,
            layer++
        )
        simulationTreeTripleBuffer.back.add(bounds)
        simulationTreeTripleBuffer.update()
    }

    public fun connect(inSimId: Short, inSocket: SimulationSocketSide, outSimId: Short, outSocket: SimulationSocketSide): Boolean {
        val `in` = simulationRepository.get(inSimId)
        if (`in` == null) return false
        val out = simulationRepository.get(outSimId)
        if (out == null) return false
        return `in`.connect(out, inSocket, outSocket)
    }

    public fun getBounds(id: Short): SimulationBounds? {
        return simulationTreeTripleBuffer.getActiveBuffer().get(id)
    }

    public fun getSimulation(id: Short): Simulation? {
        return simulationRepository.get(id)
    }

    public fun getAll(): ObjectCollection<Simulation> {
        return simulationRepository.getAll()
    }

    public fun getSimulationId(worldX: Int, worldY: Int): Short {
        val chunkX: Int = worldX shr Constants.CHUNK_SIZE_LOG_2
        val chunkY: Int = worldY shr Constants.CHUNK_SIZE_LOG_2
        val list = simulationTreeTripleBuffer.back.get(chunkX, chunkY)
        for (i in list.size - 1 downTo 0) {
            if (list[i].isNullOrEmpty()) continue
            val first = list[i].firstOrNull()
            if (first != null) return first.simulationId
        }
        return -1
    }

    public fun update(
        id: Short, worldX: Int, worldY: Int,
    ): Unit? = simulationRepository.get(id)?.let { simulation ->
        val bounds = simulationTreeTripleBuffer.back.remove(simulation.id)
        if (bounds == null) return@let

        val centerChunkX: Int = worldX shr Constants.CHUNK_SIZE_LOG_2
        val centerChunkY: Int = worldY shr Constants.CHUNK_SIZE_LOG_2
        if (centerChunkX != bounds.centerChunkX || centerChunkY != bounds.centerChunkY) {
            bounds.update(worldX, worldY, bounds.simulationLayer)
        }

        simulationTreeTripleBuffer.back.add(bounds)
        simulationTreeTripleBuffer.update()
    }

}
