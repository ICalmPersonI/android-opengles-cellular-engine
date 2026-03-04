package com.calmperson.spatial_grid.impl.processor

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.api.gl.off_render_processor.metric.OffRenderProcessorMetricBroadcast
import com.calmperson.spatial_grid.impl.processor.task.ApplyInputBufferTask
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.spatial_grid.impl.instance.SpatialGridInstanceImpl
import com.calmperson.spatial_grid.impl.processor.task.ApplyByteBufferTask
import com.calmperson.spatial_grid.impl.processor.task.ApplyUint8BufferTask
import com.calmperson.spatial_grid.impl.processor.task.RepeatableComputeTask
import com.calmperson.spatial_grid.impl.processor.task.RequestUint8BufferTask
import com.calmperson.spatial_grid.impl.utils.Utils.readResourceFile
import com.calmperson.uint8_buffer.api.Uint8Buffer
import kotlinx.coroutines.CompletableDeferred
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

internal class SpatialGridProcessorImpl(
    private val glObjectAllocator: GlObjectAllocator,
    metricBroadcast: OffRenderProcessorMetricBroadcast,
    offRenderGlContextExecutor: OffRenderGlContextExecutor,
) : OffRenderProcessor(offRenderGlContextExecutor, metricBroadcast, glObjectAllocator), SpatialGridProcessor {

    private val repeatableTasks = ConcurrentHashMap<Long, UUID>()


    override suspend fun startRepeatableComputeTask(
        instance: SpatialGridInstanceImpl,
        fragmentShader: String,
        tileSize: TileSize,
        afterEnd: (Long) -> Unit
    ) {
        createQueue(instance.id)

        repeatableTasks[instance.id]?.let { taskId -> cancelTask(taskId) }

        val taskId = UUID.randomUUID()
        val task = RepeatableComputeTask(
            id = taskId,
            shaderProgram = glObjectAllocator.createShaderProgram(
                vertexShader = readResourceFile("/shaders/base_vertex.glsl"),
                fragmentShader = fragmentShader
            ),
            tileSize = tileSize.size,
            spatialGridTripleBuffer = instance.tripleBuffer,
            afterEnd = afterEnd
        )

        repeatableTasks[instance.id] = taskId
        pushTask(instance.id, task)
    }

    override suspend fun stopRepeatableTask(instance: SpatialGridInstanceImpl) {
        repeatableTasks.remove(instance.id)?.let { taskId -> cancelTask(taskId) }
    }

    override suspend fun isRepeatableTaskActive(instance: SpatialGridInstanceImpl): Boolean  {
        return repeatableTasks[instance.id]?.let { taskId -> isTaskActive(taskId) } ?: false
    }

    override suspend fun applyInputBuffer(
        instance: SpatialGridInstanceImpl,
        tileSize: TileSize
    ) {
        createQueue(instance.id)

        val inputBuffer = instance.inputTripleBuffer.back.copy()
        instance.inputTripleBuffer.clear()
        val task = ApplyInputBufferTask(
            id = UUID.randomUUID(),
            shaderProgram = glObjectAllocator.createShaderProgram(
                vertexShader = readResourceFile("/shaders/base_vertex.glsl"),
                fragmentShader = readResourceFile("/shaders/processor/copy_fragment.glsl")
            ),
            tileSize = tileSize.size,
            spatialGridTripleBuffer = instance.tripleBuffer,
            inputBuffer = inputBuffer
        )

        pushTask(instance.id, task)
    }

    override suspend fun applyByteBuffer(instance: SpatialGridInstanceImpl, byteArray: ByteArray) {
        createQueue(instance.id)

        val task = ApplyByteBufferTask(
            id = UUID.randomUUID(),
            spatialGridTripleBuffer = instance.tripleBuffer,
            spatialGridWriteBuffer = instance.writeBuffer,
            byteArray = byteArray
        )

        pushTask(instance.id, task)
    }

    override suspend fun applyUint8Buffer(instance: SpatialGridInstanceImpl, buffer: Uint8Buffer) {
        createQueue(instance.id)

        val task = ApplyUint8BufferTask(
            id = UUID.randomUUID(),
            spatialGridTripleBuffer = instance.tripleBuffer,
            spatialGridWriteBuffer = instance.writeBuffer,
            buffer = buffer
        )

        pushTask(instance.id, task)
    }

    override suspend fun <T> requestUint8Buffer(
        instance: SpatialGridInstanceImpl, result: suspend (Uint8Buffer) -> T
    ): CompletableDeferred<T> {
        createQueue(instance.id)

        val done = CompletableDeferred<T>()
        val task = RequestUint8BufferTask(
            id = UUID.randomUUID(),
            spatialGridTripleBuffer = instance.tripleBuffer,
            spatialGridReadBuffer = instance.readBuffer,
            result = { buffer ->
                done.complete(result.invoke(buffer))
            }
        )

        pushTask(instance.id, task)

        return done
    }


}