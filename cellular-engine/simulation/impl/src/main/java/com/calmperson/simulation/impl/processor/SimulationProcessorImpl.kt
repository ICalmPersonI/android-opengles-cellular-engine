package com.calmperson.simulation.impl.processor

import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.geomenty.FullscreenQuad
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.rule.Rule
import com.calmperson.simulation.api.simulation.input_buffer.SimulationInputBuffer
import com.calmperson.simulation.impl.spatial_grid.MutableSpatialGrid
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.lang.Integer.min
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

public class SimulationProcessorImpl(
    private val glContextExecutor: OffRenderGlContextExecutor,
    private val glObjectAllocator: GlObjectAllocator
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

        private const val U_VALUES = "u_values"
        private const val BASE_DELAY = 10L
    }

    private val fullscreenQuad: FullscreenQuad = glObjectAllocator.createFullScreenQuad()
    private val fbo: FrameBufferObject = glObjectAllocator.createFrameBufferObject()
    private val gl3: Gl3 = glObjectAllocator.getGl3Object()

    private val queue = ArrayDeque<SimulationProcessorTask>()
    private val isActive = HashMap<UUID, Boolean>()

    private var isLoopRunning: Boolean = false
    private var job: Job? = null

    private var delayMs: AtomicLong = AtomicLong(BASE_DELAY)

    override suspend fun <T : MutableSpatialGrid> start(
        id: UUID, spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>, rule: Rule, tileSize: Int
    ) = withContext(glContextExecutor.dispatcher) {
            if (isActive[id] ?: false) return@withContext
            val task = ComputeTask(
                id = id,
                spatialGridTripleBuffer = spatialGridTripleBuffer,
                shaderProgram = glObjectAllocator.createShaderProgram(
                    vertexShader = VERTEX_SHADER,
                    fragmentShader = rule.fragmentShader
                ),
                tileSize = tileSize,
                start = System.currentTimeMillis(),
            )
            queue.addLast(task)

            isActive[id] = true

            if (!isLoopRunning) {
                job = createLoop()
            }
    }

    override fun <T : MutableSpatialGrid> applyInputBuffer(
        id: UUID,
        spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
        inputBuffer: SimulationInputBuffer,
    ): Job = glContextExecutor.run {
        val task = ApplyInputBufferTask(
            id = id,
            spatialGridTripleBuffer = spatialGridTripleBuffer,
            inputBuffer = inputBuffer,
            shaderProgram = glObjectAllocator.createShaderProgram(
                vertexShader = VERTEX_SHADER,
                fragmentShader = COPY_FRAGMENT_SHADER
            )
        )
        queue.addLast(task)

        if (!isLoopRunning) {
            job = createLoop()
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
            for (task in queue) {
                task.destroy()
            }
        }

        glContextExecutor.destroy()
    }

    private fun createLoop(): Job = glContextExecutor.run {
        isLoopRunning = true
        fbo.bind()
        fullscreenQuad.bind()

        while (queue.isNotEmpty() && isLoopRunning) {
            var size = queue.size
            while (size-- > 0) {

                val task = queue.removeFirst()
                if (task is ComputeTask<*> && !(isActive[task.id] ?: false)) {
                    task.destroy()
                    continue
                }

                if (task.fence?.isComplete() ?: true) {
                    when (task) {
                        is ComputeTask<*> -> {
                            if (task.fence != null) {
                                task.spatialGridTripleBuffer.update()
                                //Logger.info { "${System.currentTimeMillis() - task.start}ms" }
                            }
                            execute(task)
                        }
                        is ApplyInputBufferTask<*> -> {
                            if (task.fence == null) {
                                execute(task)
                            } else {
                                val back = task.spatialGridTripleBuffer.back

                                back.bind()
                                task.inputBuffer.apply(back)
                                val fence = glObjectAllocator.createFence()
                                fence.isComplete(100)
                                fence.destroy()

                                task.spatialGridTripleBuffer.update()
                                continue
                            }
                        }
                    }
                }

                queue.addLast(task)
            }

            delay(delayMs.get())
        }

        isLoopRunning = false
    }

    private suspend fun execute(task: ComputeTask<*>) {
        val read = task.spatialGridTripleBuffer.getCurrentReadBuffer()
        val back = task.spatialGridTripleBuffer.back

        val width = read.width
        val height = read.height

        back.bind()
        back.attach(fbo)

        read.bind()
        task.shaderProgram.bind()
        task.shaderProgram.setUniform1i(U_VALUES, 0)

        val tileSize = task.tileSize
        val tilesWidth = (width + tileSize - 1) / tileSize
        val tilesHeight = (height + tileSize - 1) / tileSize
        for (tileX in 0 until tilesWidth) {
            for (tileY in 0 until tilesHeight) {
                val x = tileX * tileSize
                val y = tileY * tileSize
                val tileWidth = min(tileSize, width - x)
                val tileHeight = min(tileSize, height - y)

                gl3.glViewport(
                    x.toFloat(), y.toFloat(),
                    tileWidth.toFloat(), tileHeight.toFloat()
                )
                fullscreenQuad.draw()
            }
        }

        task.fence?.destroy()
        task.fence = glObjectAllocator.createFence()
        task.start = System.currentTimeMillis()
    }


    private suspend fun execute(task: ApplyInputBufferTask<*>) {
        val read = task.spatialGridTripleBuffer.getCurrentReadBuffer()
        val back = task.spatialGridTripleBuffer.back

        back.bind()
        back.attach(fbo)

        read.bind()
        task.shaderProgram.bind()
        task.shaderProgram.setUniform1i(U_VALUES, 0)
        gl3.glViewport(0f, 0f, read.width.toFloat(), read.height.toFloat())
        fullscreenQuad.draw()

        task.fence?.destroy()
        task.fence = glObjectAllocator.createFence()
    }

}