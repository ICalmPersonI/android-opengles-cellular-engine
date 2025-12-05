package com.calmperson.core.simulation


import com.calmperson.api.cellstate.CellStateTransitionTable
import com.calmperson.api.Constants.CHUNK_SIZE_LOG2
import com.calmperson.api.Repository
import com.calmperson.api.simulation.Simulation
import com.calmperson.api.simulation.SimulationManager
import com.calmperson.api.scene.SimulationBounds
import com.calmperson.spatial_grid_processor.SpatialGridProcessorFactory
import com.calmperson.spatial_grid_processor.SpatialGridUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tinylog.Logger
import java.io.File
import java.util.UUID


public class SimulationManagerImpl(
    private val repository: Repository<Simulation>,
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
    ): UUID {
        val id = UUID.randomUUID()
        val spatialGridProcessor = spatialGridProcessorFactory.create()
        val simulation = SimulationInstance(
            id, width, height,
            transitionTable,
            spatialGridProcessor, spatialGridUtils,
            scope
        )
        repository.put(simulation)

        return id
    }

    override fun remove(id: UUID) {
        repository.remove(id)?.dispose()
    }

    public override fun putCells(bounds: SimulationBounds, centerX: Int, centerY: Int, cellState: Byte, radius: Int): Boolean {
        val simulationId = bounds.simulationId
        val simulation = repository.get(simulationId)
        if (simulation == null) {
            Logger.error { "Unable to put cells: simulation with id $simulationId was not found." }
            return false
        }

        val normX = centerX - (bounds.left shl CHUNK_SIZE_LOG2)
        val normY = centerY - (bounds.bottom shl CHUNK_SIZE_LOG2)

        return simulation.putCells(normX, normY, cellState, radius)
    }

    public override fun releaseInputBuffers() {
        repository.getAll().forEach { it.releaseInputBuffer() }
    }

    public override fun get(id: UUID): Simulation? {
        return repository.get(id)
    }

    public override suspend fun save(dir: File): Unit = withContext(Dispatchers.IO) {
        repository.save(dir)
    }

    public override suspend fun load(dir: Array<File>): Unit = withContext(Dispatchers.IO) {
        repository.load(dir)
    }

    public override fun dispose() {
        repository.getAll().forEach { it.dispose() }
    }

}
