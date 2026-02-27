package com.calmperson.simulation.impl


import com.calmperson.cell_state_counter.api.CellStateCounter
import com.calmperson.layout.api.SimulationBoundsManager
import com.calmperson.layout.api.SimulationBoundsProvider
import com.calmperson.simulation.api.simulation.rule.Rule
import com.calmperson.simulation.api.simulation.Simulation
import com.calmperson.simulation.api.simulation.SimulationManager
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.simulation.impl.long_id.LongId
import com.calmperson.simulation.impl.statistics.SimulationStatisticBroadcastImpl
import com.calmperson.simulation.impl.statistics.SimulationStatisticsImpl
import com.calmperson.spatial_grid.api.InitialContent
import com.calmperson.spatial_grid.api.SpatialGridInstanceProvider
import com.calmperson.spatial_grid.api.SpatialGridManager
import org.tinylog.Logger
import java.io.File
import java.util.concurrent.ConcurrentHashMap


internal class SimulationManagerImpl(
    override val spatialGridManager: SpatialGridManager,
    override val simulationBoundsManager: SimulationBoundsManager,
    private val cellStateCounter: CellStateCounter,
): SimulationManager {

    override val spatialGridProvider: SpatialGridInstanceProvider
        get() = spatialGridManager

    override val simulationBoundsProvider: SimulationBoundsProvider
        get() = simulationBoundsManager

    private companion object {
        private val TAG = SimulationManagerImpl::class.simpleName
    }

    private val aliveSimulations = ConcurrentHashMap<Long, SimulationImpl>()

    override suspend fun create(
        x: Int, y: Int,
        width: Int, height: Int,
        tileSize: TileSize,
        rule: Rule, initialContent: InitialContent
    ): Long {
        val id = LongId.generateId()
        val widthInTiles = tileSize.sizeInTiles(width)
        val heightInTiles = tileSize.sizeInTiles(height)

        val simulation = SimulationImpl(
            id = id,
            spatialGridInstance = spatialGridManager.create(
                id = id,
                tileSize = tileSize,
                widthInTiles = widthInTiles,
                heightInTiles = heightInTiles,
                initialContent = initialContent
            ),
            bounds = simulationBoundsManager.create(
                id = id,
                x = x shr tileSize.log2,
                y = y shr tileSize.log2,
                height = widthInTiles,
                width = heightInTiles
            ),
            statistics = SimulationStatisticsImpl(
                broadcast = SimulationStatisticBroadcastImpl(),
                cellStateCounter = cellStateCounter
            ),
            _rule = rule
        )

        aliveSimulations[id] = simulation

        return id
    }

    override suspend fun start(id: Long, tileSize: TileSize) {
        val simulation = aliveSimulations.get(id)
        if (simulation == null) {
            Logger.error { "Unable to start: simulation with id $id was not found." }
            return
        }

        spatialGridManager.startRepeatableComputeTask(
            id = simulation.id,
            fragmentShader = simulation.rule.fragmentShader,
            tileSize = tileSize
        ) { computeDuration ->
            simulation.statistics.update(computeDuration.toInt())
        }
    }

    override suspend fun isRunning(id: Long): Boolean {
        return spatialGridManager.isRepeatableTaskActive(id)
    }

    override suspend fun stop(id: Long) {
        spatialGridManager.stopRepeatableTask(id)
    }

    override suspend fun updateCellStateCount(id: Long) {
        val simulation = aliveSimulations[id]
        if (simulation == null) {
            Logger.error { "Unable to update cell state count: simulation with id $id was not found." }
            return
        }

        spatialGridManager.requestUint8Buffer(id) { buffer ->
            simulation.statistics.update(0, buffer)
        }
    }

    override suspend fun releaseInputBuffers() {
        aliveSimulations.values.forEach { simulation ->
            spatialGridManager.applyInputBuffer(simulation.id)
        }
    }

    override suspend fun remove(id: Long) {
        aliveSimulations.remove(id)?.dispose()
    }

    override suspend fun putCells(simId: Long, centerX: Int, centerY: Int, cellState: Byte, radius: Int): Boolean {
        val simulation = aliveSimulations.get(simId)
        if (simulation == null) {
            Logger.error { "Unable to put cells: simulation with id $simId was not found." }
            return false
        }

        return spatialGridManager.putCells(
            id = simulation.id,
            centerX = centerX,
            centerY = centerY,
            cellState = cellState,
            radius = radius
        )
    }

    override suspend fun get(id: Long): Simulation? {
        return aliveSimulations.get(id)
    }

    override suspend fun save(id: Long, dir: File) {
    }

    override suspend fun load(id: Long, dir: File) {
    }

    override suspend fun saveAll(dir: File) {

    }

    override suspend fun dispose() {
        aliveSimulations.clear()
        simulationBoundsManager.dispose()
        spatialGridManager.dispose()
    }

}
