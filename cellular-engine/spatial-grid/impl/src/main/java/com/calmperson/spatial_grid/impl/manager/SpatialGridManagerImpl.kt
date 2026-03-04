package com.calmperson.spatial_grid.impl.manager

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.off_render_processor.metric.OffRenderProcessorMetricBroadcast
import com.calmperson.local_storage.api.repository.LocalRepository
import com.calmperson.initial_content.InitialContent
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.impl.processor.SpatialGridProcessor
import com.calmperson.spatial_grid.api.SpatialGridInstance
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.spatial_grid.impl.instance.InitialContentImpl.createBuffer
import com.calmperson.spatial_grid.impl.instance.SpatialGridInstanceImpl
import kotlinx.coroutines.CompletableDeferred
import java.io.File

internal class SpatialGridManagerImpl(
    override val processorMetricBroadcast: OffRenderProcessorMetricBroadcast,
    private val spatialGridProcessor: SpatialGridProcessor,
    private val repository: LocalRepository<SpatialGridInstanceImpl>,
    private val glObjectAllocator: GlObjectAllocator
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

    override suspend fun scaleSpatialGridProcessorDelay(scaleFactor: Float) {
        spatialGridProcessor.scaleDelay(scaleFactor)
    }

    override suspend fun get(id: Long): SpatialGridInstance? {
        return repository.get(id)
    }

    override suspend fun remove(id: Long) {
        repository.remove(id)
    }

    override suspend fun startRepeatableComputeTask(id: Long, fragmentShader: String, tileSize: TileSize, afterEnd: (Long) -> Unit) {
        val spatialGridInstance = repository.get(id) ?: return
        spatialGridProcessor.startRepeatableComputeTask(spatialGridInstance, fragmentShader, tileSize, afterEnd)
    }

    override suspend fun stopRepeatableTask(id: Long) {
        val spatialGridInstance = repository.get(id) ?: return
        spatialGridProcessor.stopRepeatableTask(spatialGridInstance)
    }

    override suspend fun isRepeatableTaskActive(id: Long): Boolean {
        val spatialGridInstance = repository.get(id) ?: return false
        return spatialGridProcessor.isRepeatableTaskActive(spatialGridInstance)
    }

    override suspend fun requestByteArray(
        id: Long,
        result: suspend (ByteArray) -> ByteArray
    ): CompletableDeferred<ByteArray>? {
        val spatialGridInstance = repository.get(id) ?: return null
        return spatialGridProcessor.requestUint8Buffer(spatialGridInstance) { buffer ->
            result.invoke(buffer.toByteArray())
        }
    }

    override suspend fun applyInputBuffer(id: Long) {
        val spatialGridInstance = repository.get(id) ?: return

        if (spatialGridInstance.inputTripleBuffer.back.isEmpty()) return

        spatialGridProcessor.applyInputBuffer(
            instance = spatialGridInstance,
            tileSize = spatialGridInstance.inputTripleBuffer.back.tileSize
        )
    }

    override suspend fun putCells(
        id: Long, centerX: Int, centerY: Int,
        cellStateId: UByte, radius: Int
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
                back.put(x, y,cellStateId)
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