package com.calmperson.spatial_grid.impl.manager

import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.gl_object.factory.GlObjectFactory
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.spatial_grid.api.SpatialGridContent
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.SpatialGridInstance
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.spatial_grid.impl.instance.SpatialGridContentHelper.createBuffer
import com.calmperson.spatial_grid.impl.instance.SpatialGridInstanceImpl
import com.calmperson.spatial_grid.impl.processor.task.ApplyByteArrayTask
import com.calmperson.spatial_grid.impl.processor.task.ComputeTask
import com.calmperson.spatial_grid.impl.processor.task.RepeatableComputeTask
import com.calmperson.spatial_grid.impl.processor.task.RequestUint8BufferTask
import com.calmperson.spatial_grid.impl.utils.Utils.readResourceFile
import com.calmperson.uint8_buffer.api.Uint8Buffer
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import kotlinx.coroutines.CompletableDeferred
import org.tinylog.kotlin.Logger
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger

internal class SpatialGridManagerImpl(
    private val offRenderProcessor: OffRenderProcessor,
    private val glObjectFactory: GlObjectFactory,
    private val deferredDeletionQueue: DeferredDeletionQueue,
) : SpatialGridManager {

    private val cache = Long2ObjectOpenHashMap<SpatialGridInstanceImpl>()
    private val syncCache = Long2ObjectMaps.synchronize(cache)

    override suspend fun create(
        id: Long,
        tileSize: TileSize, widthInTiles: Int, heightInTiles: Int,
        spatialGridInitialContent: SpatialGridContent
    ): SpatialGridInstance {
        val width = tileSize.sizeInUnits(widthInTiles)
        val height = tileSize.sizeInUnits(heightInTiles)

        val instance = SpatialGridInstanceImpl.create(
            id = id,
            width = width,
            height = height,
            tileSize = tileSize,
            glObjectFactory = glObjectFactory,
        )

        syncCache[id] = instance

        val initialBuffer = createBuffer(spatialGridInitialContent, width, height)
        applyByteArray(instance, initialBuffer)

        return instance
    }

    override fun get(id: Long): SpatialGridInstance? {
        return syncCache.get(id)
    }

    override fun getAll(): List<SpatialGridInstance> {
        return syncCache.values.toList()
    }

    override suspend fun delete(id: Long) {
        val instance = syncCache.remove(id) ?: throw IllegalStateException()
        offRenderProcessor.shutdownQueue(id) {
            deferredDeletionQueue.enqueue(*instance.spatialGridDoubleBufferView.release())
            deferredDeletionQueue.enqueue(*instance.spatialGridDoubleBuffer.release())
            deferredDeletionQueue.enqueue(instance.writeBuffer)
            deferredDeletionQueue.enqueue(instance.readBuffer)
        }
    }

    override suspend fun fillWith(id: Long, spatialGridContent: SpatialGridContent) {
        val instance = syncCache.get(id) ?: throw IllegalStateException()

        val width = instance.writeBuffer.width
        val height = instance.writeBuffer.height

        val buffer = createBuffer(spatialGridContent, width, height)
        applyByteArray(instance, buffer)
    }

    override suspend fun submitTask(
        id: Long,
        fragmentShader: String,
        tileSize: TileSize,
        onEnd: (Int) -> Unit
    ): UUID {
        val spatialGridInstance = syncCache.get(id) ?: throw IllegalStateException()
        val taskId = UUID.randomUUID()
        val task = ComputeTask(
            id = taskId,
            shaderProgram = glObjectFactory.createShaderProgram(
                vertexShader = readResourceFile("/shaders/base_vertex.glsl"),
                fragmentShader = fragmentShader
            ),
            tileSize = tileSize.size,
            spatialGridDoubleBufferView = spatialGridInstance.spatialGridDoubleBufferView,
            spatialGridDoubleBuffer = spatialGridInstance.spatialGridDoubleBuffer,
            afterEnd = onEnd
        )

        val queueId = spatialGridInstance.id
        offRenderProcessor.pushTask(queueId, task)

        return taskId
    }

    override suspend fun submitRepeatableTask(
        id: Long,
        fragmentShader: String,
        tileSize: TileSize,
        onEnd: (Int) -> Unit
    ): UUID {
        val spatialGridInstance = syncCache.get(id) ?: throw IllegalStateException()
        val taskId = UUID.randomUUID()
        val task = RepeatableComputeTask(
            id = taskId,
            shaderProgram = glObjectFactory.createShaderProgram(
                vertexShader = readResourceFile("/shaders/base_vertex.glsl"),
                fragmentShader = fragmentShader
            ),
            tileSize = tileSize.size,
            spatialGridDoubleBufferView = spatialGridInstance.spatialGridDoubleBufferView,
            spatialGridDoubleBuffer = spatialGridInstance.spatialGridDoubleBuffer,
            afterEnd = onEnd
        )

        val queueId = spatialGridInstance.id
        offRenderProcessor.pushTask(queueId, task)

        return taskId
    }

    override suspend fun applyByteArray(id: Long, byteArray: ByteArray) {
        val instance  = syncCache.get(id) ?: throw IllegalStateException()
        val task = ApplyByteArrayTask(
            id = UUID.randomUUID(),
            spatialGridDoubleBufferView = instance.spatialGridDoubleBufferView,
            spatialGridDoubleBuffer = instance.spatialGridDoubleBuffer,
            spatialGridWriteBuffer = instance.writeBuffer,
            byteArray = byteArray
        )

        val queueId = instance.id
        offRenderProcessor.pushTask(queueId, task)
    }

    override suspend fun toByteArray(id: Long): ByteArray {
        val spatialGridInstance = syncCache.get(id) ?: throw IllegalStateException()
        return requestUint8Buffer(spatialGridInstance) { buffer ->
            buffer.toByteArray()
        }.await()
    }

    override suspend fun applyInputBuffer(id: Long): CompletableDeferred<Unit> {
        val instance = syncCache.get(id) ?: throw IllegalStateException()

        val inputBuffer = instance.inputBuffer.copy()

        val actualBuffer = requestUint8Buffer(instance) { buffer ->
            buffer.toByteArray()
        }.await()

        inputBuffer.apply(actualBuffer)

        val done = CompletableDeferred<Unit>()
        applyByteArray(instance, actualBuffer) {
            instance.inputDoubleBufferView.lockBackBuffer()
            instance.inputDoubleBufferView.getBackBuffer().clear()
            instance.inputDoubleBufferView.unlockBackBuffer()
            instance.inputBuffer.clear()
            done.complete(Unit)
        }

        return done
    }

    override suspend fun applyDirtyInputBuffers() {
        for (instance in syncCache.values) {
            if (instance.inputBuffer.isEmpty()) continue
            applyInputBuffer(instance.id).await()
        }
    }

    override fun setCellStateColorTable(id: Long, table: CellStateColorTable) {
        val instance = syncCache.get(id) ?: throw IllegalStateException()
        instance.setCellStateColorTable(table)
    }

    override fun putCells(
        id: Long, centerX: Int, centerY: Int,
        cellStateId: UByte, radius: Int
    ) {
        val spatialGridInstance = syncCache.get(id) ?: throw IllegalStateException()

        val inputBuffer = spatialGridInstance.inputBuffer

        val startY = centerY - radius
        val startX = centerX - radius
        val endY = centerY + radius
        val endX = centerX + radius

        var y = startY
        while (y <= endY) {
            var x = startX
            while (x <= endX) {
                inputBuffer.put(x, y,cellStateId)
                x++
            }
            y++
        }

        spatialGridInstance.inputDoubleBufferView.lockBackBuffer()
        val back = spatialGridInstance.inputDoubleBufferView.getBackBuffer()
        inputBuffer.copy(back)
        spatialGridInstance.inputDoubleBufferView.unlockBackBuffer()
    }

    override suspend fun release(): CompletableDeferred<Unit> {
        val done = CompletableDeferred<Unit>()
        val counter = AtomicInteger(syncCache.keys.size)
        syncCache.long2ObjectEntrySet().forEach { (id, instance) ->
            offRenderProcessor.shutdownQueue(id) {
                deferredDeletionQueue.enqueue(*instance.spatialGridDoubleBufferView.release())
                deferredDeletionQueue.enqueue(*instance.spatialGridDoubleBuffer.release())
                deferredDeletionQueue.enqueue(instance.writeBuffer)
                deferredDeletionQueue.enqueue(instance.readBuffer)

                if (counter.decrementAndGet() == 0) {
                    done.complete(Unit)
                }
            }
        }
        syncCache.clear()

        Logger.info { "All instances have been released." }

        return done
    }

    private suspend fun applyByteArray(
        instance: SpatialGridInstanceImpl,
        byteArray: ByteArray,
        onEnd: (() -> Unit)? = null
    ) {
        val task = ApplyByteArrayTask(
            id = UUID.randomUUID(),
            spatialGridDoubleBufferView = instance.spatialGridDoubleBufferView,
            spatialGridDoubleBuffer = instance.spatialGridDoubleBuffer,
            spatialGridWriteBuffer = instance.writeBuffer,
            byteArray = byteArray,
            onEnd = onEnd
        )

        val queueId = instance.id
        offRenderProcessor.pushTask(queueId, task)
    }

    private suspend fun <T> requestUint8Buffer(
        instance: SpatialGridInstanceImpl, result: (Uint8Buffer) -> T
    ): CompletableDeferred<T> {
        val done = CompletableDeferred<T>()
        val task = RequestUint8BufferTask(
            id = UUID.randomUUID(),
            spatialGridDoubleBuffer = instance.spatialGridDoubleBuffer,
            spatialGridReadBuffer = instance.readBuffer,
            result = { buffer -> done.complete(result.invoke(buffer)) }
        )

        val queueId = instance.id
        offRenderProcessor.pushTask(queueId, task)

        return done
    }

}