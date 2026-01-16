package com.calmperson.spatial_grid.impl.processor

import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.fence.Fence
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.geomenty.FullscreenQuad
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.rule.api.Rule
import com.calmperson.spatial_grid.api.processor.SimulationProcessor
import com.calmperson.spatial_grid.api.grid.SpatialGrid
import com.calmperson.spatial_grid.api.grid.SpatialGrid.Companion.CHUNK_SIZE
import com.calmperson.spatial_grid.impl.grid.SpatialGridTripleBuffer
import com.calmperson.triple_buffer.TripleBuffer
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

public class SimulationProcessorImpl(
    private val offRenderGlContextExecutor: OffRenderGlContextExecutor,
    private val fullscreenQuad: Lazy<FullscreenQuad>,
    private val fbo: Lazy<FrameBufferObject>,
    private val fenceFactory: () -> Fence,
    private val shaderCompiler: (vertexShader: String, fragmentShader: String) -> ShaderProgram,
) : SimulationProcessor {

    private companion object {
        private const val VERTEX_SHADER = """#version 300 es
        layout(location = 0) in vec2 aPos;
        out vec2 vUV;

        void main() {
            gl_Position = vec4(aPos, 0.0, 1.0);
        }
        """

        private const val U_VALUES = "u_values"
    }

    private val queue = ArrayDeque<SimulationProcessorTask>()
    private val isActive = hashMapOf<UUID, AtomicBoolean>()

    private val isLoopRunning: AtomicBoolean = AtomicBoolean(false)
    private var job: Job? = null

    override fun start(id: UUID, tripleBuffer: TripleBuffer<SpatialGrid>, rule: Rule) {
        if (isActive.get(id)?.get() ?: false) return

        val task = SimulationProcessorTask(
            id = id,
            tripleBuffer = tripleBuffer as SpatialGridTripleBuffer,
            shaderProgram = offRenderGlContextExecutor.runBlockingResult {
                shaderCompiler.invoke(
                    VERTEX_SHADER,
                    rule.fragmentShader
                )
            },
            start = System.currentTimeMillis(),
        )
        queue.addLast(task)

        isActive.computeIfAbsent(id) { AtomicBoolean(true) }
        isActive[id]?.set(true)

        if (!isLoopRunning.get()) {
            startLoop()
        }
    }

    override fun isRunning(id: UUID): Boolean {
        return isActive.get(id)?.get() ?: false
    }

    override fun stop(id: UUID) {
        isActive.get(id)?.set(false)
    }

    public override fun dispose() {
        isLoopRunning.set(false)
        runBlocking {
            job?.cancelAndJoin()
        }

        offRenderGlContextExecutor.runBlockingResult {
            fullscreenQuad.value.destroy()
            fbo.value.destroy()
            for (task in queue) {
                task.destroy()
            }
        }

        offRenderGlContextExecutor.destroy()
    }

    private fun startLoop() {
        job = offRenderGlContextExecutor.run {
            isLoopRunning.set(true)
            fbo.value.bind()
            fullscreenQuad.value.bind()
            while (queue.isNotEmpty() && isLoopRunning.get()) {
                val size = queue.size
                for (i in 0 until size) {

                    val task = queue.removeFirst()
                    if (!(isActive.get(task.id)?.get() ?: false)) {
                        task.destroy()
                        continue
                    }

                    if (task.fence?.isComplete() ?: true) {
                        if (task.fence != null) {
                            task.tripleBuffer.update()
                            //Logger.info { "${System.currentTimeMillis() - task.start}ms" }
                        }
                        execute(task)
                    }

                    queue.addLast(task)
                }
                delay(10)
            }

            isLoopRunning.set(false)
        }
    }

    private suspend fun execute(task: SimulationProcessorTask) {
        val active = task.tripleBuffer.getActiveBuffer()
        val back = task.tripleBuffer.back

        val width = active.totalWidth
        val height = active.totalHeight
        val widthInChunks = active.widthInChunks
        val heightInChunks = active.heightInChunks
        Gl3.glViewport(0, 0, width.toFloat(), height.toFloat())

        back.bindSrcTexture()
        fbo.value.attachTexture(back.getSrcTextureHandle())

        active.bindSrcTexture()
        task.shaderProgram.bind()
        task.shaderProgram.setUniform1i(U_VALUES, 0)
        //fullscreenQuad.value.draw()
        for (chunkX in 0 until widthInChunks) {
            for (chunkY in 0 until heightInChunks) {
                val x = chunkX * CHUNK_SIZE
                val y = chunkY * CHUNK_SIZE
                Gl3.glViewport(x, y, CHUNK_SIZE.toFloat(), CHUNK_SIZE.toFloat())
                fullscreenQuad.value.draw()
            }
        }

        task.fence?.destroy()
        task.fence = fenceFactory.invoke()
        task.start = System.currentTimeMillis()
    }

}