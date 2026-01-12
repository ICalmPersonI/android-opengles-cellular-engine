package com.calmperson.impl.core.simulation.processor

import com.calmperson.api.core.simulation.Simulation
import com.calmperson.api.core.simulation.SimulationProcessor
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.fence.Fence
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.geomenty.FullscreenQuad
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.impl.core.spatial_grid.SpatialGridTripleBuffer
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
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


    private val shaderProgram: ShaderProgram? = null

    private val queue = ArrayDeque<SimulationProcessorTask>()

    private val isLoopRunning: AtomicBoolean = AtomicBoolean(false)
    private var job: Job? = null

    public fun poll(simulation: Simulation) {
        if (!isLoopRunning.get()) {
            startLoop()
        }
        val task = SimulationProcessorTask(
            simulation = simulation,
            fence = fenceFactory.invoke()
        )
        queue.addLast(task)
    }

    public fun dispose() {
        isLoopRunning.set(false)
        runBlocking {
            job?.cancelAndJoin()
        }

        fullscreenQuad.value.destroy()
        fbo.value.destroy()
        for (task in queue) {
            task.fence.destroy()
        }

        shaderProgram?.destroy()

        offRenderGlContextExecutor.destroy()
    }

    private fun startLoop() {
        job = offRenderGlContextExecutor.run {
            isLoopRunning.set(true)
            while (queue.isNotEmpty() && isLoopRunning.get()) {
                val task = queue.removeFirst()
                if (!task.fence.isComplete()) {
                    queue.addLast(task)
                    continue
                }
                task.simulation.spatialGridTripleBuffer._update()

                if (!task.simulation.isRunning()) {
                    continue
                }

                compute(task)
                delay(10)
            }
            isLoopRunning.set(false)
        }
    }

    private suspend fun compute(task: SimulationProcessorTask) {
        val tripleBuffer = task.simulation.spatialGridTripleBuffer as SpatialGridTripleBuffer
        val active = tripleBuffer.getActiveBuffer()
        val back = tripleBuffer.back

        back.bindSrcTexture()
        fbo.value.attachTexture(back.getSrcTextureHandle())

        active.bindSrcTexture()
        fullscreenQuad.value.draw()

        task.fence = fenceFactory.invoke()
        queue.addLast(task)
    }

}