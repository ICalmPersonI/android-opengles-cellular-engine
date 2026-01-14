package com.calmperson.impl.core.simulation.processor

import com.calmperson.api.core.simulation.Simulation
import com.calmperson.api.core.simulation.SimulationProcessor
import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.fence.Fence
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.geomenty.FullscreenQuad
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.impl.core.spatial_grid.SpatialGridTripleBuffer
import com.calmperson.rule.api.Rule
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.tinylog.Logger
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
    }

    private val queue = ArrayDeque<SimulationProcessorTask>()

    private val isLoopRunning: AtomicBoolean = AtomicBoolean(false)
    private var job: Job? = null

    public fun poll(simulation: Simulation, rule: Rule) {
        val task = SimulationProcessorTask(
            start = System.currentTimeMillis(),
            simulation = simulation,
            shaderProgram = offRenderGlContextExecutor.runBlockingResult { shaderCompiler.invoke(VERTEX_SHADER, rule.fragmentShader) }
        )
        queue.addLast(task)

        if (!isLoopRunning.get()) {
            startLoop()
        }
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

                val task = queue.removeFirst()
                if (!task.simulation.isRunning()) {
                    task.destroy()
                    continue
                }

                if (task.fence?.isComplete() ?: true) {
                    if (task.fence != null) {
                        task.simulation.spatialGridTripleBuffer.update()
                        Logger.info { "${System.currentTimeMillis() - task.start}ms" }
                    }
                    execute(task)
                }

                queue.addLast(task)

                delay(10)
            }
            isLoopRunning.set(false)
        }
    }

    private suspend fun execute(task: SimulationProcessorTask) {
        val tripleBuffer = task.simulation.spatialGridTripleBuffer as SpatialGridTripleBuffer
        val active = tripleBuffer.getActiveBuffer()
        val back = tripleBuffer.back

        Gl3.glViewport(active.totalWidth.toFloat(), active.totalHeight.toFloat())

        back.bindSrcTexture()
        fbo.value.attachTexture(back.getSrcTextureHandle())

        active.bindSrcTexture()
        task.shaderProgram.bind()
        task.shaderProgram.setUniformI("u_values", 0)
        fullscreenQuad.value.draw()

        task.fence?.destroy()
        task.fence = fenceFactory.invoke()
        task.start = System.currentTimeMillis()
    }

}