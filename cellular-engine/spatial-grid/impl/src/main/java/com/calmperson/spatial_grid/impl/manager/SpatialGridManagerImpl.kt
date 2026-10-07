package com.calmperson.spatial_grid.impl.manager

import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.gl_object.factory.GlObjectFactory
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.SpatialGridContext
import com.calmperson.spatial_grid.api.tile.TileArray
import com.calmperson.spatial_grid.impl.context.SpatialGridContextImpl
import com.calmperson.spatial_grid.impl.processor.task.ApplyByteArrayTask
import com.calmperson.spatial_grid.impl.processor.task.transition.TransitionTask
import com.calmperson.spatial_grid.impl.processor.task.transition.RepeatableTransitionTask
import com.calmperson.spatial_grid.impl.processor.task.RequestUint8BufferTask
import com.calmperson.spatial_grid.impl.processor.task.ResetTask
import com.calmperson.uint8_buffer.api.Uint8Buffer
import kotlinx.coroutines.CompletableDeferred
import org.tinylog.kotlin.Logger
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class SpatialGridManagerImpl(
    private val offRenderProcessor: OffRenderProcessor,
    private val glObjectFactory: GlObjectFactory,
    private val deferredDeletionQueue: DeferredDeletionQueue,
    spatialGridSize: TileArray
) : SpatialGridManager {

    companion object {
        private val DEFAULT_VERTEX_SHADER = run {
            val resource = object {}.javaClass.getResource("/shaders/base_vertex.glsl")
                ?: throw IllegalArgumentException("Resource not found: /shaders/base_vertex.glsl")
            resource.readText()
        }
    }

    private val spatialGridContext: SpatialGridContextImpl = SpatialGridContextImpl.create(
        size = spatialGridSize,
        glObjectFactory = glObjectFactory,
    )

    override suspend fun setColorScheme(colors: List<Color>) {
        spatialGridContext.setColors(colors)
    }

    override fun get(): SpatialGridContext = spatialGridContext

    override suspend fun submitTransitionTask(
        fragmentShader: String,
        onEnd: (Int) -> Unit
    ): Uuid {
        val context = spatialGridContext
        val taskId = Uuid.random()
        val task = TransitionTask(
            id = taskId,
            shaderProgram = glObjectFactory.createShaderProgram(
                vertexShader = DEFAULT_VERTEX_SHADER,
                fragmentShader = fragmentShader
            ),
            size = context.size,
            spatialGridTripleBufferView = context.spatialGridTripleBufferView,
            spatialGridDoubleBuffer = context.spatialGridDoubleBuffer,
            afterEnd = onEnd
        )

        offRenderProcessor.pushTask(0, task)

        return taskId
    }

    override suspend fun submitRepeatableTransitionTask(
        fragmentShader: String,
        onEnd: (Int) -> Unit
    ): Uuid {
        val context = spatialGridContext
        val taskId = Uuid.random()
        val task = RepeatableTransitionTask(
            id = taskId,
            shaderProgram = glObjectFactory.createShaderProgram(
                vertexShader = DEFAULT_VERTEX_SHADER,
                fragmentShader = fragmentShader
            ),
            size = context.size,
            spatialGridTripleBufferView = context.spatialGridTripleBufferView,
            spatialGridDoubleBuffer = context.spatialGridDoubleBuffer,
            afterEnd = onEnd
        )

        offRenderProcessor.pushTask(0, task)

        return taskId
    }

    override suspend fun submitTask(fragmentShader: String, onEnd: (Int) -> Unit): Uuid {
        val context = spatialGridContext
        val taskId = Uuid.random()
        val task = ResetTask(
            id = taskId,
            shaderProgram = glObjectFactory.createShaderProgram(
                vertexShader = DEFAULT_VERTEX_SHADER,
                fragmentShader = fragmentShader
            ),
            size = context.size,
            spatialGridTripleBufferView = context.spatialGridTripleBufferView,
            spatialGridDoubleBuffer = context.spatialGridDoubleBuffer,
            afterEnd = onEnd
        )

        offRenderProcessor.pushTask(0, task)

        return taskId
    }

    override suspend fun cancelTask(taskId: Uuid) {
        offRenderProcessor.cancelTask(taskId)
    }

    override suspend fun applyByteArray(byteArray: ByteArray) {
        val size = byteArray.size
        val gridArea = spatialGridContext.size.length * spatialGridContext.size.length

        if (size == 0) throw IllegalStateException()

        val context = spatialGridContext
        val task = ApplyByteArrayTask(
            id = Uuid.random(),
            spatialGridTripleBufferView = context.spatialGridTripleBufferView,
            spatialGridDoubleBuffer = context.spatialGridDoubleBuffer,
            spatialGridWriteBuffer = context.writeBuffer,
            byteArray = ByteArray(gridArea) { i -> byteArray[i % size] }
        )

        offRenderProcessor.pushTask(0, task)
    }

    override suspend fun toByteArray(): ByteArray {
        val context = spatialGridContext
        return requestUint8Buffer(context) { buffer ->
            buffer.toByteArray()
        }.await()
    }

    override suspend fun applyInputBuffer(): CompletableDeferred<Unit> {
        val context = spatialGridContext

        val inputBuffer = context.inputBuffer.copy()

        val actualBuffer = requestUint8Buffer(context) { buffer ->
            buffer.toByteArray()
        }.await()

        inputBuffer.apply(actualBuffer)

        val done = CompletableDeferred<Unit>()
        applyByteArray(actualBuffer) {
            context.inputDoubleBufferView.lockBackBuffer()
            context.inputDoubleBufferView.getBackBuffer().clear()
            context.inputDoubleBufferView.unlockBackBuffer()
            context.inputBuffer.clear()
            done.complete(Unit)
        }

        return done
    }

    override fun putCells(
        centerX: Int, centerY: Int,
        cellState: UByte, radius: Int
    ) {
        val context = spatialGridContext

        val inputBuffer = context.inputBuffer

        val startY = centerY - radius
        val startX = centerX - radius
        val endY = centerY + radius
        val endX = centerX + radius

        var y = startY
        while (y <= endY) {
            var x = startX
            while (x <= endX) {
                inputBuffer.put(x, y,cellState)
                x++
            }
            y++
        }

        context.inputDoubleBufferView.lockBackBuffer()
        val back = context.inputDoubleBufferView.getBackBuffer()
        inputBuffer.copy(back)
        context.inputDoubleBufferView.unlockBackBuffer()
    }

    override suspend fun release(): CompletableDeferred<Unit> {
        val context = spatialGridContext
        val done = CompletableDeferred<Unit>()
        offRenderProcessor.shutdownTaskQueue(0) {
            deferredDeletionQueue.enqueue(*context.spatialGridTripleBufferView.release())
            deferredDeletionQueue.enqueue(*context.spatialGridDoubleBuffer.release())
            deferredDeletionQueue.enqueue(context.writeBuffer)
            deferredDeletionQueue.enqueue(context.readBuffer)

            done.complete(Unit)
        }
        Logger.info { "SpatialGridManager have been released." }
        return done
    }

    private suspend fun applyByteArray(
        byteArray: ByteArray,
        onEnd: (() -> Unit)? = null
    ) {
        val task = ApplyByteArrayTask(
            id = Uuid.random(),
            spatialGridTripleBufferView = spatialGridContext.spatialGridTripleBufferView,
            spatialGridDoubleBuffer = spatialGridContext.spatialGridDoubleBuffer,
            spatialGridWriteBuffer = spatialGridContext.writeBuffer,
            byteArray = byteArray,
            onEnd = onEnd
        )

        offRenderProcessor.pushTask(0, task)
    }

    private suspend fun <T> requestUint8Buffer(
        context: SpatialGridContextImpl, result: (Uint8Buffer) -> T
    ): CompletableDeferred<T> {
        val done = CompletableDeferred<T>()
        val task = RequestUint8BufferTask(
            id = Uuid.random(),
            spatialGridDoubleBuffer = context.spatialGridDoubleBuffer,
            spatialGridReadBuffer = context.readBuffer,
            result = { buffer -> done.complete(result.invoke(buffer)) }
        )

        offRenderProcessor.pushTask(0, task)

        return done
    }

}