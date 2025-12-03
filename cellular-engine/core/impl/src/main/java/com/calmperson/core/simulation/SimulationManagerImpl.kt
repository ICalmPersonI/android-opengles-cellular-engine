package com.calmperson.core.simulation


import com.calmperson.api.CellStateTransitionTable
import com.calmperson.api.Constants.CHUNK_SIZE_LOG2
import com.calmperson.api.simulation.Simulation
import com.calmperson.api.simulation.SimulationManager
import com.calmperson.api.SimulationRepository
import com.calmperson.api.simulation.SimulationBounds
import com.calmperson.spatial_grid_processor.SpatialGridProcessorFactory
import com.calmperson.spatial_grid_processor.SpatialGridUtils
import kotlinx.coroutines.CoroutineScope
import org.tinylog.Logger


public class SimulationManagerImpl(
    private val simulationRepository: SimulationRepository,
    private val spatialGridProcessorFactory: SpatialGridProcessorFactory,
    private val spatialGridUtils: SpatialGridUtils
): SimulationManager {

    private companion object {
        private val TAG = SimulationManagerImpl::class.simpleName
    }

    public override fun create(
        width: Int, height: Int,
        transitionTable: CellStateTransitionTable,
        scope: CoroutineScope,
    ): Short {
        val id = simulationRepository.getNextId()
        val spatialGridProcessor = spatialGridProcessorFactory.create()
        val simulation = SimulationInstance(
            id, width, height,
            transitionTable,
            spatialGridProcessor, spatialGridUtils,
            scope
        )
        simulationRepository.put(simulation)

        return id
    }

    public override fun putCells(bounds: SimulationBounds, centerX: Int, centerY: Int, cellState: Byte, radius: Int): Boolean {
        val simulationId = bounds.simulationId
        val simulation = simulationRepository.get(simulationId)
        if (simulation == null) {
            Logger.error { "Unable to put cells: simulation with id $simulationId was not found." }
            return false
        }

        val normX = centerX - (bounds.getLeft() shl CHUNK_SIZE_LOG2)
        val normY = centerY - (bounds.getBottom() shl CHUNK_SIZE_LOG2)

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
