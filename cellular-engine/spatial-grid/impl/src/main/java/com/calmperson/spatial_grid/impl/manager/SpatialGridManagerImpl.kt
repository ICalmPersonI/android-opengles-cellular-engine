package com.calmperson.spatial_grid.impl.manager

import com.calmperson.api.gl.gl_object.factory.GlObjectFactory
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.local_storage.api.repository.LocalRepository
import com.calmperson.spatial_grid.api.InitialContent
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.SpatialGridInstance
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.spatial_grid.impl.instance.InitialContentImpl.createBuffer
import com.calmperson.spatial_grid.impl.instance.SpatialGridInstanceImpl
import com.calmperson.spatial_grid.impl.processor.task.ApplyByteArrayTask
import com.calmperson.spatial_grid.impl.processor.task.ApplyInputBufferTask
import com.calmperson.spatial_grid.impl.processor.task.RepeatableComputeTask
import com.calmperson.spatial_grid.impl.processor.task.RequestUint8BufferTask
import com.calmperson.spatial_grid.impl.utils.Utils.readResourceFile
import com.calmperson.uint8_buffer.api.Uint8Buffer
import kotlinx.coroutines.CompletableDeferred
import org.tinylog.kotlin.Logger
import java.io.File
import java.util.UUID

internal class SpatialGridManagerImpl(
    private val offRenderProcessor: OffRenderProcessor,
    private val glObjectFactory: GlObjectFactory,
    private val repository: LocalRepository<SpatialGridInstanceImpl>,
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
            glObjectFactory = glObjectFactory,
        )

        repository.put(instance)

        val initialBuffer = createBuffer(initialContent, width, height)
        applyByteArray(instance, initialBuffer)

        return instance
    }

    override fun get(id: Long): SpatialGridInstance? {
        return repository.get(id)
    }

    override fun remove(id: Long) {
        repository.remove(id)
    }

    override suspend fun submitRepeatableTask(
        id: Long,
        fragmentShader: String,
        tileSize: TileSize,
        onEnd: suspend (Long) -> Unit
    ): UUID? {
        val spatialGridInstance = repository.get(id) ?: return null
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

    override suspend fun toByteArray(id: Long): ByteArray? {
        val spatialGridInstance = repository.get(id) ?: return null
        return requestUint8Buffer(spatialGridInstance) { buffer ->
            buffer.toByteArray()
        }.await()
    }

    override suspend fun applyInputBuffer(id: Long) {
        val spatialGridInstance = repository.get(id) ?: return

        if (spatialGridInstance.inputBuffer.isEmpty()) return

        applyInputBuffer(
            instance = spatialGridInstance,
        )
    }

    override suspend fun applyDirtyInputBuffers() {
        for (instance in repository.getAll()) {
            applyInputBuffer(instance.id)
        }
    }

    override suspend fun putCells(
        id: Long, centerX: Int, centerY: Int,
        cellStateId: UByte, radius: Int
    ): Boolean {
        val spatialGridInstance = repository.get(id) ?: return false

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

        return true
    }

    override suspend fun load(id: Long, dir: File) {
        repository.load(id, dir)
    }

    override suspend fun save(id: Long, dir: File) {
        repository.save(id, dir)
    }

    override suspend fun release() {
        repository.getAll().forEach { it.release() }
        Logger.info { "Has been released." }
    }

    private suspend fun applyInputBuffer(instance: SpatialGridInstanceImpl) {
        val inputBuffer = instance.inputBuffer.copy()

        instance.inputDoubleBufferView.lockBackBuffer()
        instance.inputDoubleBufferView.getBackBuffer().clear()
        instance.inputDoubleBufferView.unlockBackBuffer()
        instance.inputBuffer.clear()

        val task = ApplyInputBufferTask(
            id = UUID.randomUUID(),
            spatialGridDoubleBufferView = instance.spatialGridDoubleBufferView,
            spatialGridDoubleBuffer = instance.spatialGridDoubleBuffer,
            inputBuffer = inputBuffer
        )

        val queueId = instance.id
        offRenderProcessor.pushTask(queueId, task)
    }

    private suspend fun applyByteArray(instance: SpatialGridInstanceImpl, byteArray: ByteArray) {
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

    private suspend fun <T> requestUint8Buffer(
        instance: SpatialGridInstanceImpl, result: suspend (Uint8Buffer) -> T
    ): CompletableDeferred<T> {
        val done = CompletableDeferred<T>()
        val task = RequestUint8BufferTask(
            id = UUID.randomUUID(),
            spatialGridDoubleBuffer = instance.spatialGridDoubleBuffer,
            spatialGridReadBuffer = instance.readBuffer,
            result = { buffer ->
                done.complete(result.invoke(buffer))
            }
        )

        val queueId = instance.id
        offRenderProcessor.pushTask(queueId, task)

        return done
    }

}