package com.calmperson.core.simulation


import com.calmperson.api.CellStateTransitionTable
import com.calmperson.api.Constants.CHUNK_SIZE_LOG2
import com.calmperson.api.simulation.Simulation
import com.calmperson.api.simulation.SimulationManager
import com.calmperson.api.SimulationRepository
import com.calmperson.core.scene.aabbtree.DynamicAABBTree
import com.calmperson.core.scene.aabbtree.AABBTreeImpl
import com.calmperson.core.scene.simulation.bounds.SimulationBoundsManager
import com.calmperson.core.triplebuffer.ThreadSafeTripleBuffer
import com.calmperson.spatial_grid_processor.SpatialGridProcessorFactory
import com.calmperson.spatial_grid_processor.SpatialGridUtils
import kotlinx.coroutines.CoroutineScope
import org.tinylog.Logger


public class SimulationManagerImpl(
    private val simulationRepository: SimulationRepository,
    private val spatialGridProcessorFactory: SpatialGridProcessorFactory,
    private val spatialGridUtils: SpatialGridUtils,
    private val simulationBoundsManager: SimulationBoundsManager,
    private val simulationBoundsAABBTreeTripleBuffer: ThreadSafeTripleBuffer<AABBTreeImpl, DynamicAABBTree>
): SimulationManager {

    private companion object {
        private val TAG = SimulationManagerImpl::class.simpleName
    }

    public override fun create(
        centerWorldX: Int, centerWorldY: Int,
        width: Int, height: Int,
        transitionTable: CellStateTransitionTable,
        scope: CoroutineScope,
    ) {
        val id = simulationRepository.getNextId()
        val spatialGridProcessor = spatialGridProcessorFactory.create()
        val simulation = SimulationImpl(
            id, width, height,
            transitionTable,
            spatialGridProcessor, spatialGridUtils,
            scope
        )
        simulationRepository.put(simulation)
        simulationBoundsManager.create(id, centerWorldX, centerWorldY, width, height)
        simulationBoundsAABBTreeTripleBuffer.update()
    }

    public override fun move(id: Short, worldX: Int, worldY: Int) {
        val simulation = simulationRepository.get(id)
        if (simulation == null) {
            Logger.error { "Unable to move: simulation with id $id was not found." }
            return
        }

        if (simulationBoundsManager.move(id, worldX, worldY)) {
            simulationBoundsAABBTreeTripleBuffer.update()
        }

    }

    public override fun putCells(centerX: Int, centerY: Int, cellState: Byte, radius: Int): Boolean {
        val simulationBounds = simulationBoundsManager.get(centerX, centerY)
        if (simulationBounds == null) {
            Logger.error { "No simulation found at x=$centerX, y=$centerY." }
            return false
        }

        val simulationId = simulationBounds.simulationId
        val simulation = simulationRepository.get(simulationId)
        if (simulation == null) {
            Logger.error { "Unable to put cells: simulation with id $simulationId was not found." }
            return false
        }

        val normX = centerX - (simulationBounds.getLeft() shl CHUNK_SIZE_LOG2)
        val normY = centerY - (simulationBounds.getBottom() shl CHUNK_SIZE_LOG2)

        return simulation.putCells(normX, normY, cellState, radius)
    }

    public override fun releaseInputBuffers() {
        simulationRepository.getAll().forEach { it.releaseInputBuffer() }
    }

    public override fun get(id: Short): Simulation? {
        return simulationRepository.get(id)
    }

    public override fun dispose() {
        simulationRepository.getAll().forEach { it.dispose() }
    }

}
