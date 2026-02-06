package com.calmperson.simulation.impl.processor

import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.geomenty.FullscreenQuad
import com.calmperson.api.gl.texture.Texture
import com.calmperson.simulation.api.native_ops.CellStateCounter
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.rule.Rule
import com.calmperson.simulation.impl.spatial_grid.MutableSpatialGrid
import com.calmperson.simulation.api.spatial_grid.input_buffer.SpatialGridInputBuffer
import com.calmperson.simulation.api.statistic_broadcast.SimulationStatisticBroadcast
import com.calmperson.simulation.impl.cell_state.CellStateRegistryImpl
import com.calmperson.simulation.impl.processor.task.ApplyInputBufferTask
import com.calmperson.simulation.impl.processor.task.ComputeTask
import com.calmperson.simulation.impl.processor.task.CountCellStateTask
import com.calmperson.simulation.impl.processor.task.SimulationProcessorTask
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

public class SimulationProcessorImpl(
    private val glContextExecutor: OffRenderGlContextExecutor,
    private val glObjectAllocator: GlObjectAllocator,
    private val cellSateCounter: CellStateCounter,
) : SimulationProcessor {

    private companion object {

        private const val VERTEX_SHADER = """#version 300 es
        layout(location = 0) in vec2 aPos;
        out vec2 vUV;

        void main() {
            gl_Position = vec4(aPos, 0.0, 1.0);
        }
        """

        private const val COPY_FRAGMENT_SHADER = """#version 300 es
        uniform lowp usampler2D u_values;

        out uvec4 fragColor;

        void main() {
            ivec2 coord = ivec2(gl_FragCoord.xy);
            fragColor = texelFetch(u_values, coord, 0);
        }
        """

        private const val BASE_DELAY = 10L
    }

    private val fullscreenQuad: FullscreenQuad = glObjectAllocator.createFullScreenQuad()
    private val fbo: FrameBufferObject = glObjectAllocator.createFrameBufferObject()
    private val gl3: Gl3 = glObjectAllocator.getGl3Object()

    private val highPriorityQueue = ArrayDeque<SimulationProcessorTask>()
    private val lowPriorityQueue = ArrayDeque<ComputeTask<*>>()

    private val isActive = HashMap<UUID, Boolean>()

    private var isLoopRunning: Boolean = false
    private var job: Job? = null

    private var delayMs: AtomicLong = AtomicLong(BASE_DELAY)

    override suspend fun <T : MutableSpatialGrid> start(
        id: UUID,
        spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
        statisticBroadcast: SimulationStatisticBroadcast,
        rule: Rule,
        tileSize: Int
    ) = withContext(glContextExecutor.dispatcher) {
            if (isActive[id] ?: false) return@withContext
            val task = ComputeTask(
                id = id,
                spatialGridTripleBuffer = spatialGridTripleBuffer,
                statisticBroadcast = statisticBroadcast,
                gl3 = gl3,
                fbo = fbo,
                fullscreenQuad = fullscreenQuad,
                fenceFactory = { glObjectAllocator.createFence() },
                shaderProgram = glObjectAllocator.createShaderProgram(
                    vertexShader = VERTEX_SHADER,
                    fragmentShader = rule.fragmentShader
                ),
                tileSize = tileSize,
                start = System.currentTimeMillis(),
            )
            lowPriorityQueue.addLast(task)

            isActive[id] = true

            if (!isLoopRunning) {
                job = launchLoop()
            }
    }

    override fun <T : MutableSpatialGrid> applyInputBuffer(
        id: UUID,
        spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
        inputBuffer: SpatialGridInputBuffer,
        tileSize: Int
    ): Job = glContextExecutor.run {
        val task1 = ComputeTask(
            id = id,
            spatialGridTripleBuffer = spatialGridTripleBuffer,
            gl3 = gl3,
            fbo = fbo,
            fullscreenQuad = fullscreenQuad,
            fenceFactory = { glObjectAllocator.createFence() },
            shaderProgram = glObjectAllocator.createShaderProgram(
                vertexShader = VERTEX_SHADER,
                fragmentShader = COPY_FRAGMENT_SHADER
            ),
            tileSize = tileSize,
            start = System.currentTimeMillis(),
        )

        val task2 = ApplyInputBufferTask(
            id = id,
            spatialGridTripleBuffer = spatialGridTripleBuffer,
            inputBuffer = inputBuffer,
            fenceFactory = { glObjectAllocator.createFence() },
        )
        highPriorityQueue.addFirst(task2)
        highPriorityQueue.addFirst(task1)

        if (!isLoopRunning) {
            job = launchLoop()
        }
    }

    override fun <T : MutableSpatialGrid> updateCellStateCount(
        id: UUID,
        spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
        statisticBroadcast: SimulationStatisticBroadcast
    ) : Job = glContextExecutor.run {
        val width = spatialGridTripleBuffer.back.width
        val height = spatialGridTripleBuffer.back.height
        val task = CountCellStateTask(
            id = id,
            spatialGridTripleBuffer = spatialGridTripleBuffer,
            statisticBroadcast = statisticBroadcast,
            fbo = fbo,
            textureReadBuffer = glObjectAllocator.createTextureReader(width, height, Texture.Format.GL_RED_INTEGER),
            fenceFactory = { glObjectAllocator.createFence() }
        )
        highPriorityQueue.addFirst(task)
        if (!isLoopRunning) {
            job = launchLoop()
        }
    }

    override suspend fun isRunning(id: UUID): Boolean = withContext(glContextExecutor.dispatcher) {
        isActive[id] ?: false
    }

    override suspend fun stop(id: UUID): Unit = withContext(glContextExecutor.dispatcher) {
        isActive[id] = false
    }

    override suspend fun scaleDelay(scaleFactor: Float) = withContext(glContextExecutor.dispatcher) {
        if (scaleFactor < 1f || scaleFactor > 10f) {
            return@withContext
        }
        delayMs.set((BASE_DELAY * scaleFactor).toLong())
    }

    override fun dispose() {
        glContextExecutor.runBlocking {
            isLoopRunning = false
            runBlocking {
                job?.cancelAndJoin()
            }

            fullscreenQuad.destroy()
            fbo.destroy()

            for (task in highPriorityQueue) {
                task.destroy()
            }
            for (task in lowPriorityQueue) {
                task.destroy()
            }
        }

        glContextExecutor.destroy()
    }

    private fun launchLoop(): Job = glContextExecutor.run {
        isLoopRunning = true
        fbo.bind()
        fullscreenQuad.bind()

        while ((highPriorityQueue.isNotEmpty() || lowPriorityQueue.isNotEmpty()) && isLoopRunning) {
            if (highPriorityQueue.isNotEmpty()) {
                val tasks = suspendLowPriorityQueue()
                processHighPriorityQueue()
                resumeLowPriorityQueue(tasks)
                continue
            }

            processLowPriorityQueue()

            yield()
            delay(delayMs.get())
        }

        isLoopRunning = false
    }

    private suspend fun processHighPriorityQueue() {
        while (highPriorityQueue.isNotEmpty()) {
            val task = highPriorityQueue.removeFirst()

            if (task.fence?.isComplete() ?: false) {

                if (task is ApplyInputBufferTask<*>) {
                    task.spatialGridTripleBuffer.update()
                }

                if (task is CountCellStateTask<*>) {
                    task.textureReadBuffer.bind()
                    val textureDataPtr = task.textureReadBuffer.map()
                    val count = cellSateCounter.count(
                        textureDataPtr = textureDataPtr,
                        textureWidth = task.spatialGridTripleBuffer.back.width,
                        textureHeight = task.spatialGridTripleBuffer.back.height,
                        cellStateNumber = CellStateRegistryImpl.CELL_STATES_NUMBER
                    )
                    task.textureReadBuffer.unmap()
                    task.textureReadBuffer.unbind()

                    task.statisticBroadcast.update(0, count)
                }

                task.destroy()

                continue
            }

            if (task.fence == null) {
                task.solve()
            }

            highPriorityQueue.addFirst(task)
        }
    }

    private suspend fun processLowPriorityQueue() {
        var size = lowPriorityQueue.size
        while (size-- > 0) {

            val task = lowPriorityQueue.removeFirst()

            if (!(isActive[task.id] ?: false)) {
                task.destroy()
                continue
            }

            if (task.fence?.isComplete() ?: true) {
                if (task.fence != null) {
                    task.spatialGridTripleBuffer.update()
                    val duration = (System.currentTimeMillis() - task.start).toInt()
                    task.statisticBroadcast?.update(duration)
                }
                task.solve()
            }

            lowPriorityQueue.addLast(task)
        }
    }

    private suspend fun suspendLowPriorityQueue(): List<ComputeTask<*>> {
        val tasks = mutableListOf<ComputeTask<*>>()
        while (lowPriorityQueue.isNotEmpty()) {
            val task = lowPriorityQueue.removeFirst()
            isActive[task.id] = false
            if (task.fence?.isComplete() ?: true) {
                tasks.add(task)
                task.fence?.destroy()
                task.fence = null
                continue
            }
            lowPriorityQueue.addLast(task)
        }

        return tasks
    }

    private fun resumeLowPriorityQueue(tasks: List<ComputeTask<*>>) {
        for (task in tasks) {
            isActive[task.id] = true
            lowPriorityQueue.addLast(task)
        }
    }

}