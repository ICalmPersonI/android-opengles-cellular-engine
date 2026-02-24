package com.calmperson.spatial_grid.impl.manager

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.local_storage.api.repository.LocalRepository
import com.calmperson.rule.api.Rule
import com.calmperson.simulation.statistics_broadcast.api.CellIdCounter
import com.calmperson.simulation.statistics_broadcast.api.SimulationStatisticsBroadcast
import com.calmperson.spatial_grid.api.InitialContent
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.impl.processor.SpatialGridProcessor
import com.calmperson.spatial_grid.api.SpatialGridInstance
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.spatial_grid.impl.instance.InitialContentImpl.createBuffer
import com.calmperson.spatial_grid.impl.instance.SpatialGridInstanceImpl
import java.io.File

internal class SpatialGridManagerImpl(
    private val spatialGridProcessor: SpatialGridProcessor,
    private val repository: LocalRepository<SpatialGridInstanceImpl>,
    private val glObjectAllocator: GlObjectAllocator,
    private val cellIdCounter: CellIdCounter
) : SpatialGridManager {

    override suspend fun create(
        id: Long,
        tileSize: TileSize, widthInTiles: Int, heightInTiles: Int,
        initialContent: InitialContent
    ): SpatialGridInstance {
        val width = tileSize.sizeInUnits(widthInTiles)
        val height = tileSize.sizeInUnits(heightInTiles)

        val instance = SpatialGridInstanceImpl.create(
            id = id,
            width = width,
            height = height,
            tileSize = tileSize,
            glObjectAllocator = glObjectAllocator,
        )

        repository.put(instance)

        val initialBuffer = createBuffer(initialContent, width, height)
        spatialGridProcessor.applyByteBuffer(instance, initialBuffer)

        return instance
    }

    override suspend fun scaleProcessorDelay(scaleFactor: Float) {
        spatialGridProcessor.scaleDelay(scaleFactor)
    }

    override suspend fun get(id: Long): SpatialGridInstance? {
        return repository.get(id)
    }

    override suspend fun remove(id: Long) {
        repository.remove(id)
    }

    override suspend fun startRuleComputing(id: Long, rule: Rule, statisticsBroadcast: SimulationStatisticsBroadcast, tileSize: TileSize) {
        val spatialGridInstance = repository.get(id) ?: return

        spatialGridProcessor.computeRule(
            instance = spatialGridInstance,
            statisticBroadcast = statisticsBroadcast,
            rule = rule,
            tileSize = tileSize
        )
    }

    override suspend fun stopRuleComputing(id: Long) {
        val spatialGridInstance = repository.get(id) ?: return
        spatialGridProcessor.stopComputingRule(spatialGridInstance)
    }

    override suspend fun applyInputBuffer(id: Long) {
        val spatialGridInstance = repository.get(id) ?: return

        if (spatialGridInstance.inputTripleBuffer.back.isEmpty()) return

        spatialGridProcessor.applyInputBuffer(
            instance = spatialGridInstance,
            tileSize = spatialGridInstance.inputTripleBuffer.back.tileSize
        )
    }

    override suspend fun isRuleComputing(id: Long): Boolean {
        val spatialGridInstance = repository.get(id) ?: return false
        return spatialGridProcessor.isRuleComputing(spatialGridInstance)
    }

    override suspend fun collectStatistic(id: Long, statisticsBroadcast: SimulationStatisticsBroadcast) {
        val spatialGridInstance = repository.get(id) ?: return

        spatialGridProcessor.requestUint8Buffer(spatialGridInstance) { buffer ->
            val count: IntArray = cellIdCounter.count(buffer)
            statisticsBroadcast.update(0, count)
            Result.success(Unit)
        }.await()
    }

    override suspend fun putCells(
        id: Long, centerX: Int, centerY: Int,
        cellState: Byte, radius: Int
    ): Boolean {
        val spatialGridInstance = repository.get(id) ?: return false

        val back = spatialGridInstance.inputTripleBuffer.back

        val startY = centerY - radius
        val startX = centerX - radius
        val endY = centerY + radius
        val endX = centerX + radius

        var y = startY
        while (y <= endY) {
            var x = startX
            while (x <= endX) {
                back.put(x, y,cellState)
                x++
            }
            y++
        }

        spatialGridInstance.inputTripleBuffer.update()
        return true
    }

    override suspend fun load(id: Long, dir: File) {
        repository.load(id, dir)
    }

    override suspend fun save(id: Long, dir: File) {
        repository.save(id, dir)
    }

    override suspend fun dispose() {
        repository.getAll().forEach { it.dispose() }
        spatialGridProcessor.dispose()
    }

}