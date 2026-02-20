package com.calmperson.simulation.impl.simulation


import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.texture.Texture
import com.calmperson.local_storage.api.repository.LocalRepository
import com.calmperson.simulation.api.spatial_grid.InitialContent
import com.calmperson.simulation.impl.spatial_grid.SpatialGridTripleBufferFactory
import com.calmperson.simulation.api.rule.Rule
import com.calmperson.simulation.api.simulation.Simulation
import com.calmperson.simulation.api.simulation.SimulationManager
import com.calmperson.simulation.impl.spatial_grid.input_buffer.SpatialGridInputBufferTripleBufferFactory
import com.calmperson.simulation.api.tile.TileSize
import com.calmperson.simulation.impl.cell_state.CellStateRegistryImpl
import com.calmperson.simulation.impl.long_id.LongId
import com.calmperson.simulation.impl.processor.SimulationProcessor
import com.calmperson.simulation.impl.spatial_grid.input_buffer.SpatialGridInputBufferImpl
import com.calmperson.simulation.impl.spatial_grid.input_buffer.SpatialGridInputTripleBuffer
import com.calmperson.simulation.impl.spatial_grid.SpatialGridImpl
import com.calmperson.simulation.impl.statistic_broadcast.SimulationStatisticBroadcastImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tinylog.Logger
import java.io.File


internal class SimulationManagerImpl(
    private val repository: LocalRepository<SimulationImpl>,
    private val simulationProcessor: SimulationProcessor,
    private val spatialGridTripleBufferFactory: SpatialGridTripleBufferFactory<SpatialGridImpl>,
    private val spatialGridInputBufferTripleBufferFactory: SpatialGridInputBufferTripleBufferFactory<SpatialGridInputBufferImpl>,
    private val glObjectAllocator: GlObjectAllocator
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
            spatialGridReadBuffer = glObjectAllocator.createTextureReader(totalWidth, totalHeight, Texture.Format.GL_RED_INTEGER),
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

        simulationProcessor.computeRule(
            simulationId = simulation.id,
            spatialGridTripleBuffer = simulation.spatialGridTripleBuffer,
            statisticBroadcast = simulation.statisticBroadcast,
            rule = simulation.rule,
            tileSize = tileSize
        )
    }

    override suspend fun isRunning(id: Long): Boolean {
        return simulationProcessor.isRuleComputing(id)
    }

    override suspend fun stop(id: Long) {
        simulationProcessor.stopComputingRule(id)
    }

    override suspend fun updateCellStateCount(id: Long) {
        val simulation = repository.get(id)
        if (simulation == null) {
            Logger.error { "Unable to update cell state count: simulation with id $id was not found." }
            return
        }

        simulationProcessor.updateCellStateCount(
            simulationId = simulation.id,
            spatialGridTripleBuffer = simulation.spatialGridTripleBuffer,
            spatialGridReadBuffer = simulation.spatialGridReadBuffer,
            statisticBroadcast = simulation.statisticBroadcast
        )
    }

    override suspend fun releaseInputBuffers() {
        repository.getAll().filterNot {
            it.spatialGridInputTripleBuffer.back.isEmpty()
        }.forEach { simulation ->
            simulationProcessor.applyInputBuffer(
                simulationId = simulation.id,
                spatialGridTripleBuffer = simulation.spatialGridTripleBuffer,
                inputBuffer = simulation.spatialGridInputTripleBuffer.back.copy(),
                tileSize = simulation.spatialGridInputTripleBuffer.back.tileSize
            )
            (simulation.spatialGridInputTripleBuffer as SpatialGridInputTripleBuffer).clear()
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

    override suspend fun get(id: Long): Simulation? {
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
