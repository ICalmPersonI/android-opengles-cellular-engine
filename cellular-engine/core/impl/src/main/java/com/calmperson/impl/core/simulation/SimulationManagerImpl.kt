package com.calmperson.impl.core.simulation


import com.calmperson.api.core.Constants.CHUNK_SIZE
import com.calmperson.api.core.Constants.CHUNK_SIZE_LOG2
import com.calmperson.api.local_storage.Repository
import com.calmperson.api.core.simulation.Simulation
import com.calmperson.api.core.simulation.SimulationManager
import com.calmperson.api.core.scene.SimulationBounds
import com.calmperson.spatial_grid.api.processor.SimulationProcessor
import com.calmperson.rule.api.Rule
import com.calmperson.spatial_grid.api.grid.InitialContent
import com.calmperson.spatial_grid.api.grid.SpatialGridTripleBufferFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tinylog.Logger
import java.io.File
import java.util.UUID


public class SimulationManagerImpl(
    private val repository: Repository<Simulation>,
    private val simulationProcessor: SimulationProcessor,
    private val spatialGridTripleBufferFactory: SpatialGridTripleBufferFactory
): SimulationManager {

    private companion object {
        private val TAG = SimulationManagerImpl::class.simpleName
    }

    public override fun create(width: Int, height: Int, rule: Rule): UUID {
        val id = UUID.randomUUID()
        val simulation = SimulationImpl(
            id = id,
            width = width,
            height = height,
            rule = rule,
            spatialGridTripleBuffer = spatialGridTripleBufferFactory.create(
                width = width,
                height = height,
                initialContent = InitialContent.RANDOM
            )
        )
        repository.put(simulation)

        return id
    }

    override suspend fun start(id: UUID) {
        val simulation = repository.get(id)
        if (simulation == null) {
            Logger.error { "Unable to start: simulation with id $id was not found." }
            return
        }
        simulationProcessor.start(id, simulation.spatialGridTripleBuffer, simulation.rule, CHUNK_SIZE)
    }

    override suspend fun isRunning(id: UUID): Boolean {
        return simulationProcessor.isRunning(id)
    }

    override suspend fun stop(id: UUID) {
        simulationProcessor.stop(id)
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
        simulationProcessor.dispose()
    }

}
