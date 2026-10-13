package com.calmperson.spatial_grid.impl.manager

import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.gl_object.factory.GlObjectFactory
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.SpatialGridContext
import com.calmperson.spatial_grid.api.tile.TileArray
import com.calmperson.spatial_grid.impl.context.SpatialGridContextImpl
import com.calmperson.spatial_grid.impl.task.ClearRequest
import com.calmperson.spatial_grid.impl.task.transition.TransitionTask
import com.calmperson.spatial_grid.impl.task.transition.RepeatableTransitionTask
import com.calmperson.spatial_grid.impl.task.ResetRequest
import com.calmperson.spatial_grid.impl.task.io.read.ReadTileData
import com.calmperson.spatial_grid.impl.task.io.read.ReadRequest
import com.calmperson.spatial_grid.impl.task.io.write.WriteTileData
import com.calmperson.spatial_grid.impl.task.io.write.WriteRequest
import kotlinx.coroutines.CompletableDeferred
import org.tinylog.kotlin.Logger
import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class, ExperimentalAtomicApi::class)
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

        private val COPY_FRAGMENT_SHADER = run {
            val resource = object {}.javaClass.getResource("/shaders/copy_fragment.glsl")
                ?: throw IllegalArgumentException("Resource not found: /shaders/copy_fragment.glsl")
            resource.readText()
        }

        private val CLEAR_FRAGMENT_SHADER = run {
            val resource = object {}.javaClass.getResource("/shaders/clear_fragment.glsl")
                ?: throw IllegalArgumentException("Resource not found: /shaders/clear_fragment.glsl")
            resource.readText()
        }
    }

    private val spatialGridContext: SpatialGridContextImpl = SpatialGridContextImpl.create(
        size = spatialGridSize,
        glObjectFactory = glObjectFactory,
    )

    private val isGridEmpty = AtomicBoolean(true)

    override suspend fun setColorScheme(colors: List<Color>) {
        spatialGridContext.setColors(colors)
    }

    override fun get(): SpatialGridContext = spatialGridContext

    override fun isGridEmpty(): Boolean = isGridEmpty.load()

    override suspend fun submitTask(
        fragmentShader: String,
        onEnd: (Int) -> Unit
    ): Uuid {
        val context = spatialGridContext
        val taskId = Uuid.random()
        val task = TransitionTask(
            id = taskId,
            transitionShader = glObjectFactory.createShaderProgram(
                vertexShader = DEFAULT_VERTEX_SHADER,
                fragmentShader = fragmentShader
            ),
            size = context.size,
            spatialGridTripleBufferView = context.spatialGridTripleBufferView,
            spatialGridDoubleBuffer = context.spatialGridDoubleBuffer,
            onEnd = onEnd
        )

        offRenderProcessor.pushTask(task)

        return taskId
    }

    override suspend fun submitRepeatableTask(
        fragmentShader: String,
        onEnd: (Int) -> Unit
    ): Uuid {
        val context = spatialGridContext
        val taskId = Uuid.random()
        val task = RepeatableTransitionTask(
            id = taskId,
            transitionShader = glObjectFactory.createShaderProgram(
                vertexShader = DEFAULT_VERTEX_SHADER,
                fragmentShader = fragmentShader
            ),
            size = context.size,
            spatialGridTripleBufferView = context.spatialGridTripleBufferView,
            spatialGridDoubleBuffer = context.spatialGridDoubleBuffer,
            onEnd = onEnd
        )

        offRenderProcessor.pushTask(task)

        return taskId
    }

    override suspend fun submitResetRequest(
        fragmentShader: String,
        onEnd: (Int) -> Unit
    ): Uuid {
        val context = spatialGridContext
        val taskId = Uuid.random()
        val task = ResetRequest(
            id = taskId,
            resetShader = glObjectFactory.createShaderProgram(
                vertexShader = DEFAULT_VERTEX_SHADER,
                fragmentShader = fragmentShader
            ),
            size = context.size,
            spatialGridTripleBufferView = context.spatialGridTripleBufferView,
            spatialGridDoubleBuffer = context.spatialGridDoubleBuffer,
            onEnd = { isGridEmpty.store(false) }
        )

        offRenderProcessor.pushTask(task)

        return taskId
    }

    override suspend fun clear() {
        val context = spatialGridContext

        val taskId = Uuid.random()
        val task = ClearRequest(
            id = taskId,
            clearShader = glObjectFactory.createShaderProgram(
                vertexShader = DEFAULT_VERTEX_SHADER,
                fragmentShader = CLEAR_FRAGMENT_SHADER
            ),
            size = context.size,
            spatialGridTripleBufferView = context.spatialGridTripleBufferView,
            spatialGridDoubleBuffer = context.spatialGridDoubleBuffer,
            onEnd = { isGridEmpty.store(true) }
        )

        offRenderProcessor.pushTask(task)
    }

    override suspend fun cancelTask(taskId: Uuid) {
        offRenderProcessor.cancelTask(taskId)
    }

    override suspend fun applyInputBuffer(): CompletableDeferred<Unit> {
        val context = spatialGridContext

        val inputBuffer = context.inputBuffer.copy()

        val tileSize = context.size.tileSize
        val tiles = inputBuffer.getTileBounds()

        val actualTiles = readRequest(
            context = context,
            tiles = tiles.map { (x, y, width, height) ->
                ReadTileData(x * tileSize, y * tileSize, width, height)
            },
            bufferSize = inputBuffer.bufferSize
        ).await()

        inputBuffer.apply(actualTiles)

        return writeRequest(
            context = context,
            tiles = tiles.mapIndexed { index, (x, y, width, height) ->
                WriteTileData(x * tileSize, y * tileSize, width, height, actualTiles[index])
            },
            bufferSize = inputBuffer.bufferSize
        ) {
            context.inputDoubleBufferView.lockBackBuffer()
            context.inputDoubleBufferView.getBackBuffer().clear()
            context.inputDoubleBufferView.unlockBackBuffer()
            context.inputBuffer.clear()
        }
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
        offRenderProcessor.shutdown {
            deferredDeletionQueue.enqueue(*context.spatialGridTripleBufferView.release())
            deferredDeletionQueue.enqueue(*context.spatialGridDoubleBuffer.release())
            deferredDeletionQueue.enqueue(context.writeBuffer)
            deferredDeletionQueue.enqueue(context.readBuffer)

            done.complete(Unit)
        }

        Logger.info { "SpatialGridManager have been released." }

        return done
    }

    private suspend fun readRequest(
        context: SpatialGridContextImpl,
        tiles: List<ReadTileData>,
        bufferSize: Int
    ): CompletableDeferred<List<ByteArray>> {
        val done = CompletableDeferred<List<ByteArray>>()
        val task = ReadRequest(
            id = Uuid.random(),

            tiles = tiles,
            bufferSize = bufferSize,

            spatialGridDoubleBuffer = context.spatialGridDoubleBuffer,
            spatialGridReadBuffer = context.readBuffer,
            onEndResult = { tiles -> done.complete(tiles) }
        )

        offRenderProcessor.pushTask(task)

        return done
    }

    private suspend fun writeRequest(
        context: SpatialGridContextImpl,
        tiles: List<WriteTileData>,
        bufferSize: Int,
        onEnd: () -> Unit
    ): CompletableDeferred<Unit> {
        val done = CompletableDeferred<Unit>()
        val task = WriteRequest(
            id = Uuid.random(),

            tiles = tiles,
            bufferSize = bufferSize,

            size = context.size,
            copyShader = glObjectFactory.createShaderProgram(
                vertexShader = DEFAULT_VERTEX_SHADER,
                fragmentShader = COPY_FRAGMENT_SHADER
            ),

            spatialGridTripleBufferView = context.spatialGridTripleBufferView,
            spatialGridDoubleBuffer = context.spatialGridDoubleBuffer,
            spatialGridWriteBuffer = context.writeBuffer,
            onEnd = {
                done.complete(Unit)
                onEnd.invoke()
            }
        )

        offRenderProcessor.pushTask(task)

        return done
    }

}