package com.calmperson.simulation.impl


import android.util.Log
import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.rule.api.Rule
import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.api.SimulationManager
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.simulation.impl.long_id.LongId
import com.calmperson.simulation.impl.statistics.SimulationStatisticBroadcastImpl
import com.calmperson.simulation.impl.statistics.SimulationStatisticsImpl
import com.calmperson.initial_content.InitialContent
import com.calmperson.spatial_grid.api.SpatialGridManager
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject


internal class SimulationManagerImpl @Inject constructor(
    private val spatialGridManager: SpatialGridManager,
    private val spatialGridBoundsManager: SpatialGridBoundsManager
): SimulationManager {


    private companion object {
        private val TAG = SimulationManagerImpl::class.simpleName
        private val DEFAULT_TILE_SIZE = TileSize(256)
    }

    private val aliveSimulations = ConcurrentHashMap<Long, SimulationImpl>()

    private val subscriberId = spatialGridManager.processorMetricBroadcast.subscribe { queueId: Long, taskId: UUID, name: String, executionTime: Long ->
        aliveSimulations[queueId]?.statistics?.update(executionTime.toInt())
    }

    override suspend fun create(
        x: Int, y: Int,
        width: Int, height: Int,
        rule: Rule, initialContent: InitialContent
    ): Long {
        val id = LongId.generateId()
        val widthInTiles = DEFAULT_TILE_SIZE.sizeInTiles(width)
        val heightInTiles = DEFAULT_TILE_SIZE.sizeInTiles(height)

        val simulation = SimulationImpl(
            id = id,
            spatialGridInstance = spatialGridManager.create(
                id = id,
                tileSize = DEFAULT_TILE_SIZE,
                widthInTiles = widthInTiles,
                heightInTiles = heightInTiles,
                initialContent = initialContent
            ),
            bounds = spatialGridBoundsManager.create(
                id = id,
                x = x shr DEFAULT_TILE_SIZE.log2,
                y = y shr DEFAULT_TILE_SIZE.log2,
                height = widthInTiles,
                width = heightInTiles
            ),
            statistics = SimulationStatisticsImpl(
                broadcast = SimulationStatisticBroadcastImpl()
            ),
            _rule = rule
        )

        aliveSimulations[id] = simulation

        return id
    }

    override suspend fun get(id: Long): Simulation? {
        return aliveSimulations.get(id)
    }

    override suspend fun getAt(x: Int, y: Int): Simulation? {
        val tileX: Int = x shr DEFAULT_TILE_SIZE.log2
        val tileY: Int = y shr DEFAULT_TILE_SIZE.log2

        val bounds = spatialGridBoundsManager.get(tileX, tileY)
        return aliveSimulations[bounds?.id]
    }

    override suspend fun move(id: Long, x: Int, y: Int) {
        val tileX: Int = x shr DEFAULT_TILE_SIZE.log2
        val tileY: Int = y shr DEFAULT_TILE_SIZE.log2
        spatialGridBoundsManager.move(id, tileX, tileY)
    }

    override suspend fun requestByteArray(id: Long): ByteArray? {
        val simulation = aliveSimulations.get(id)
        if (simulation == null) {
            Log.e(TAG, "Unable to request byte array: simulation with id $id was not found.")
            return null
        }

        return spatialGridManager.requestByteArray(id) { arr -> arr }?.await()
    }

    override suspend fun start(id: Long) {
        val simulation = aliveSimulations.get(id)
        if (simulation == null) {
            Log.e(TAG, "Unable to start: simulation with id $id was not found.")
            return
        }

        spatialGridManager.startRepeatableComputeTask(
            id = simulation.id,
            fragmentShader = simulation.rule.fragmentShader,
            tileSize = DEFAULT_TILE_SIZE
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

    override suspend fun releaseInputBuffers() {
        aliveSimulations.values.forEach { simulation ->
            spatialGridManager.applyInputBuffer(simulation.id)
        }
    }

    override suspend fun remove(id: Long) {
        aliveSimulations.remove(id)?.dispose()
    }

    override suspend fun putCells(x: Int, y: Int, radius: Int, cellState: UByte): Boolean {
        val tileX: Int = x shr DEFAULT_TILE_SIZE.log2
        val tileY: Int = y shr DEFAULT_TILE_SIZE.log2
        val bounds = spatialGridBoundsManager.get(tileX, tileY)
        if (bounds == null) {
            Log.e(TAG, "No simulation found at x=$x, y=$y.")
            return false
        }

        val simulation = get(bounds.id) ?: return false

        val normX = x - (bounds.minX shl DEFAULT_TILE_SIZE.log2)
        val normY = y - (bounds.minY shl DEFAULT_TILE_SIZE.log2)

        return spatialGridManager.putCells(
            id = simulation.id,
            centerX = normX,
            centerY = normY,
            cellStateId = cellState,
            radius = radius
        )
    }

    override suspend fun save(id: Long, dir: File) {
    }

    override suspend fun load(id: Long, dir: File) {
    }

    override suspend fun saveAll(dir: File) {

    }

    override suspend fun dispose() {
        spatialGridManager.processorMetricBroadcast.unsubscribe(subscriberId)
        aliveSimulations.clear()
        spatialGridManager.dispose()

        spatialGridBoundsManager.dispose()
    }

}
