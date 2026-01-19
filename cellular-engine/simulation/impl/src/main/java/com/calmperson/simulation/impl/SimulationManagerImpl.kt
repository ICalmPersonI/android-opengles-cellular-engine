package com.calmperson.simulation.impl


import com.calmperson.api.local_storage.Repository
import com.calmperson.simulation.api.grid.InitialContent
import com.calmperson.simulation.api.grid.SpatialGridTripleBufferFactory
import com.calmperson.simulation.api.processor.SimulationProcessor
import com.calmperson.simulation.api.rule.Rule
import com.calmperson.simulation.api.simulation.Simulation
import com.calmperson.simulation.api.simulation.SimulationManager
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

    public override fun create(width: Int, height: Int, rule: Rule, initialContent: InitialContent): UUID {
        val id = UUID.randomUUID()
        val simulation = SimulationImpl(
            id = id,
            width = width,
            height = height,
            rule = rule,
            spatialGridTripleBuffer = spatialGridTripleBufferFactory.create(
                width = width,
                height = height,
                initialContent = initialContent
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
        val tileSize = 256
        simulationProcessor.start(id, simulation.spatialGridTripleBuffer, simulation.rule, tileSize)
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

    public override fun putCells(simId: UUID, centerX: Int, centerY: Int, cellState: Byte, radius: Int): Boolean {
        val simulation = repository.get(simId)
        if (simulation == null) {
            Logger.error { "Unable to put cells: simulation with id $simId was not found." }
            return false
        }

        return simulation.putCells(centerX, centerY, cellState, radius)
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
