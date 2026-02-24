package com.calmperson.spatial_grid.impl.processor

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.rule.api.Rule
import com.calmperson.simulation.statistics_broadcast.api.SimulationStatisticsBroadcast
import com.calmperson.spatial_grid.impl.processor.task.ApplyInputBufferTask
import com.calmperson.spatial_grid.impl.processor.task.ComputeRuleTask
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.spatial_grid.impl.instance.SpatialGridInstanceImpl
import com.calmperson.spatial_grid.impl.processor.task.ApplyByteBufferTask
import com.calmperson.spatial_grid.impl.processor.task.ApplyUint8BufferTask
import com.calmperson.spatial_grid.impl.processor.task.RequestUint8BufferTask
import com.calmperson.spatial_grid.impl.utils.Utils.readResourceFile
import com.calmperson.uint8_buffer.api.Uint8Buffer
import kotlinx.coroutines.CompletableDeferred
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

internal class SpatialGridProcessorImpl(
    private val glObjectAllocator: GlObjectAllocator,
    offRenderGlContextExecutor: OffRenderGlContextExecutor,
) : OffRenderProcessor(offRenderGlContextExecutor, glObjectAllocator), SpatialGridProcessor {

    private val computeRuleTasks = ConcurrentHashMap<Long, UUID>()

    override suspend fun computeRule(
        instance: SpatialGridInstanceImpl,
        statisticBroadcast: SimulationStatisticsBroadcast,
        rule: Rule,
        tileSize: TileSize
    )  {
        createQueue(instance.id)

        computeRuleTasks[instance.id]?.let { taskId -> cancelTask(taskId) }

        val taskId = UUID.randomUUID()
        val task = ComputeRuleTask(
            id = taskId,
            shaderProgram = glObjectAllocator.createShaderProgram(
                vertexShader = readResourceFile("/shaders/base_vertex.glsl"),
                fragmentShader = rule.fragmentShader
            ),
            tileSize = tileSize.size,
            spatialGridTripleBuffer = instance.tripleBuffer,
            statisticBroadcast = statisticBroadcast
        )

        computeRuleTasks[instance.id] = taskId
        pushTask(instance.id, task)
    }

    override suspend fun stopComputingRule(instance: SpatialGridInstanceImpl) {
        computeRuleTasks.remove(instance.id)?.let { taskId -> cancelTask(taskId) }
    }

    override suspend fun isRuleComputing(instance: SpatialGridInstanceImpl): Boolean  {
        return computeRuleTasks[instance.id]?.let { taskId -> isTaskActive(taskId) } ?: false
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

    override suspend fun requestUint8Buffer(
        instance: SpatialGridInstanceImpl,
        result: suspend (Uint8Buffer) -> Result<Unit>
    ): CompletableDeferred<Result<Unit>> {
        createQueue(instance.id)

        val done = CompletableDeferred<Result<Unit>>()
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