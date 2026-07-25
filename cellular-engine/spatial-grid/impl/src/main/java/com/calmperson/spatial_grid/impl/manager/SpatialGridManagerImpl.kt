package com.calmperson.spatial_grid.impl.manager

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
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
import com.calmperson.spatial_grid.impl.processor.task.ApplyInputBufferTask
import com.calmperson.spatial_grid.impl.processor.task.ComputeTask
import com.calmperson.spatial_grid.impl.processor.task.RepeatableComputeTask
import com.calmperson.spatial_grid.impl.processor.task.RequestUint8BufferTask
import com.calmperson.spatial_grid.impl.utils.Utils.readResourceFile
import com.calmperson.uint8_buffer.api.Uint8Buffer
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withContext
import org.tinylog.kotlin.Logger
import java.util.UUID

internal class SpatialGridManagerImpl(
    private val offRenderProcessor: OffRenderProcessor,
    private val offRenderGlContextScope: OffRenderGlContextScope,
    private val glObjectFactory: GlObjectFactory
) : SpatialGridManager {

    private val storage = Long2ObjectOpenHashMap<SpatialGridInstanceImpl>()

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

        storage.put(id, instance)

        val initialBuffer = createBuffer(spatialGridInitialContent, width, height)
        applyByteArray(instance, initialBuffer)

        return instance
    }

    override fun get(id: Long): SpatialGridInstance? {
        return storage.get(id)
    }

    override fun getAll(): List<SpatialGridInstance> {
        return storage.values.toList()
    }

    override suspend fun delete(id: Long) = withContext(offRenderGlContextScope.coroutineContext) {
        val instance = storage.remove(id)
        instance?.release()
        Unit
    }

    override suspend fun setCellStateColorTable(id: Long, table: CellStateColorTable) {
        val instance = storage.get(id) ?: return
        instance.setCellStateColorTable(table)
    }

    override suspend fun fillWith(id: Long, spatialGridContent: SpatialGridContent) {
        val instance = storage.get(id) ?: return

        val width = instance.writeBuffer.width
        val height = instance.writeBuffer.height

        val buffer = createBuffer(spatialGridContent, width, height)
        applyByteArray(instance, buffer)
    }

    override suspend fun submitTask(
        id: Long,
        fragmentShader: String,
        tileSize: TileSize,
        onEnd: suspend (Int) -> Unit
    ): UUID? {
        val spatialGridInstance = storage.get(id) ?: return null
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
        onEnd: suspend (Int) -> Unit
    ): UUID? {
        val spatialGridInstance = storage.get(id) ?: return null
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
        val instance  = storage.get(id) ?: return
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

    override suspend fun toByteArray(id: Long): ByteArray? {
        val spatialGridInstance = storage.get(id) ?: return null
        return requestUint8Buffer(spatialGridInstance) { buffer ->
            buffer.toByteArray()
        }.await()
    }

    override suspend fun applyInputBuffer(id: Long) {
        val spatialGridInstance = storage.get(id) ?: return

        if (spatialGridInstance.inputBuffer.isEmpty()) return

        applyInputBuffer(
            instance = spatialGridInstance,
        )
    }

    override suspend fun applyDirtyInputBuffers() {
        for (instance in storage.values) {
            applyInputBuffer(instance.id)
        }
    }

    override suspend fun putCells(
        id: Long, centerX: Int, centerY: Int,
        cellStateId: UByte, radius: Int
    ): Boolean {
        val spatialGridInstance = storage.get(id) ?: return false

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

    override suspend fun release() = withContext(offRenderGlContextScope.coroutineContext) {
        storage.values.forEach { it.release() }
        Logger.info { "All instances have been released." }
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
            result = { buffer -> done.complete(result.invoke(buffer)) }
        )

        val queueId = instance.id
        offRenderProcessor.pushTask(queueId, task)

        return done
    }

}