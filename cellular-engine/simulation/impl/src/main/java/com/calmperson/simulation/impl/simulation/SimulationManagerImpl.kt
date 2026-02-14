package com.calmperson.simulation.impl.simulation


import com.calmperson.api.local_storage.Repository
import com.calmperson.simulation.api.spatial_grid.InitialContent
import com.calmperson.simulation.impl.spatial_grid.SpatialGridTripleBufferFactory
import com.calmperson.simulation.api.rule.Rule
import com.calmperson.simulation.api.simulation.Simulation
import com.calmperson.simulation.api.simulation.SimulationManager
import com.calmperson.simulation.api.spatial_grid.input_buffer.SpatialGridInputBuffer
import com.calmperson.simulation.impl.spatial_grid.input_buffer.SpatialGridInputBufferTripleBufferFactory
import com.calmperson.simulation.api.tile.TileSize
import com.calmperson.simulation.impl.cell_state.CellStateRegistryImpl
import com.calmperson.simulation.impl.long_id.LongId
import com.calmperson.simulation.impl.spatial_grid.input_buffer.SpatialGridInputBufferImpl
import com.calmperson.simulation.impl.spatial_grid.input_buffer.SpatialGridInputTripleBuffer
import com.calmperson.simulation.impl.spatial_grid.SpatialGridImpl
import com.calmperson.simulation.impl.processor.SimulationProcessor
import com.calmperson.simulation.impl.statistic_broadcast.SimulationStatisticBroadcastImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tinylog.Logger
import java.io.File


internal class SimulationManagerImpl(
    private val repository: Repository<SimulationImpl>,
    private val simulationProcessor: SimulationProcessor,
    private val spatialGridTripleBufferFactory: SpatialGridTripleBufferFactory<SpatialGridImpl>,
    private val spatialGridInputBufferTripleBufferFactory: SpatialGridInputBufferTripleBufferFactory<SpatialGridInputBufferImpl>
): SimulationManager {

    private companion object {
        private val TAG = SimulationManagerImpl::class.simpleName
    }

    override suspend fun create(
        tileSize: TileSize,
        widthInTiles: Int, heightInTiles: Int,
        totalWidth: Int, totalHeight: Int,
        rule: Rule, initialContent: InitialContent,
        inputBufferCapacity: Int
    ): Long {
        val id = LongId.generateId()
        val simulation = SimulationImpl(
            id = id,
            spatialGridTripleBuffer = spatialGridTripleBufferFactory.create(
                width = totalWidth,
                height = totalHeight,
                tileSize = tileSize,
                initialContent = initialContent
            ),
            spatialGridInputTripleBuffer = spatialGridInputBufferTripleBufferFactory.create(
                tileSize = tileSize,
                widthInTiles = widthInTiles,
                heightInTiles = heightInTiles,
                capacity = inputBufferCapacity
            ),
            cellStateRegistry = CellStateRegistryImpl(),
            statisticBroadcast = SimulationStatisticBroadcastImpl(),
            _rule = rule,
        )

        repository.put(simulation)

        return id
    }

    override suspend fun start(id: Long, tileSize: TileSize) {
        val simulation = repository.get(id)
        if (simulation == null) {
            Logger.error { "Unable to start: simulation with id $id was not found." }
            return
        }
        simulationProcessor.start(
            id,
            simulation.spatialGridTripleBuffer,
            simulation.statisticBroadcast,
            simulation.rule,
            tileSize.size
        )
    }

    override suspend fun isRunning(id: Long): Boolean {
        return simulationProcessor.isRunning(id)
    }

    override suspend fun stop(id: Long) {
        simulationProcessor.stop(id)
    }

    override fun updateCellStateCount(id: Long) {
        val simulation = repository.get(id)
        if (simulation == null) {
            Logger.error { "Unable to update cell state count: simulation with id $id was not found." }
            return
        }
        simulationProcessor.updateCellStateCount(
            id = id,
            simulation.spatialGridTripleBuffer,
            simulation.statisticBroadcast
        )
    }

    override fun releaseInputBuffers() {
        repository.getAll().filterNot {
            it.spatialGridInputTripleBuffer.back.isEmpty()
        }.forEach {
            val copy: SpatialGridInputBuffer = it.spatialGridInputTripleBuffer.back.copy()
            simulationProcessor.applyInputBuffer(
                id = it.id,
                spatialGridTripleBuffer = it.spatialGridTripleBuffer,
                inputBuffer = copy,
                tileSize = copy.tileSize.size

            )

            (it.spatialGridInputTripleBuffer as SpatialGridInputTripleBuffer).clear()
            //it.inputTripleBuffer.update()
        }
    }

    override suspend fun remove(id: Long) {
        repository.remove(id)?.dispose()
    }

    override suspend fun putCells(simId: Long, centerX: Int, centerY: Int, cellState: Byte, radius: Int): Boolean {
        val simulation = repository.get(simId)
        if (simulation == null) {
            Logger.error { "Unable to put cells: simulation with id $simId was not found." }
            return false
        }

        return simulation.putCells(centerX, centerY, cellState, radius)
    }

    override fun get(id: Long): Simulation? {
        return repository.get(id)
    }

    override suspend fun save(dir: File): Unit = withContext(Dispatchers.IO) {
        repository.save(dir)
    }

    override suspend fun load(dir: Array<File>): Unit = withContext(Dispatchers.IO) {
        repository.load(dir)
    }

    override suspend fun dispose() {
        repository.getAll().forEach { it.dispose() }
        simulationProcessor.dispose()
    }

}
