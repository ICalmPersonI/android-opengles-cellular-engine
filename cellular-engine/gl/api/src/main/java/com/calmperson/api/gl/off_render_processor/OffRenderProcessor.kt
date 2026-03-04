package com.calmperson.api.gl.off_render_processor

import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.fence.Fence
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.geomenty.FullscreenQuad
import com.calmperson.api.gl.off_render_processor.metric.OffRenderProcessorMetricBroadcast
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTask
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTaskQueue
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import java.util.UUID

abstract class OffRenderProcessor(
    private val glContextExecutor: OffRenderGlContextExecutor,
    private val metricBroadcast: OffRenderProcessorMetricBroadcast,
    glObjectAllocator: GlObjectAllocator,
) {

    private companion object {
        private const val BASE_DELAY = 10L
        private val DELAY_SCALE_FACTOR_RANGE = 1f..10f
    }

    private val fullscreenQuad: FullscreenQuad = glObjectAllocator.createFullScreenQuad()
    private val fbo: FrameBufferObject = glObjectAllocator.createFrameBufferObject()
    private val gl3: Gl3 = glObjectAllocator.getGl3Object()
    private val fenceFactory: () -> Fence = { glObjectAllocator.createFence() }

    private val isTaskActive = HashMap<UUID, Boolean>()
    private val queues = HashMap<Long, OffRenderProcessorTaskQueue>()
    private var job: Job? = null

    private var delayMs: Long = BASE_DELAY

    suspend fun scaleDelay(scaleFactor: Float) = withContext(glContextExecutor.dispatcher) {
        if (scaleFactor !in DELAY_SCALE_FACTOR_RANGE) {
            return@withContext
        }
        delayMs = (BASE_DELAY * scaleFactor).toLong()
    }

    protected suspend fun createQueue(id: Long) = withContext(glContextExecutor.dispatcher) {
        if (queues[id] != null) return@withContext

        queues[id] = OffRenderProcessorTaskQueue(
            id = id,
            isTaskActive = isTaskActive,
            fullscreenQuad = fullscreenQuad,
            fbo = fbo,
            gl3 = gl3,
            fenceFactory = fenceFactory,
            metricBroadcast = metricBroadcast
        )
    }

    protected suspend fun pushTask(queueId: Long, task: OffRenderProcessorTask): Unit = withContext(glContextExecutor.dispatcher) {
        queues[queueId]?.push(task)
        isTaskActive[task.id] = true

        job?.cancel()
        job = startLoop()
    }

    protected suspend fun cancelTask(id: UUID) = withContext(glContextExecutor.dispatcher) {
        isTaskActive.remove(id)
    }

    protected suspend fun isTaskActive(id: UUID): Boolean = withContext(glContextExecutor.dispatcher) {
        return@withContext isTaskActive[id] ?: false
    }

    suspend fun dispose() {
        withContext(glContextExecutor.dispatcher) {
            fullscreenQuad.destroy()
            fbo.destroy()

            for (id in isTaskActive.keys) {
                isTaskActive.remove(id)
            }

            job?.cancelAndJoin()

        }

        glContextExecutor.destroy()
    }

    private fun startLoop(): Job = glContextExecutor.run {
        fullscreenQuad.bind()
        fbo.bind()

        while (true) {
            var breakLoop = true

            val iterator = queues.iterator()
            while (iterator.hasNext()) {

                val (_, queue) = iterator.next()
                if (queue.isEmpty()) {
                    iterator.remove()
                    continue
                }
                queue.compute()
                breakLoop = false

            }

            if (breakLoop) break

            yield()
            delay(delayMs)
        }

    }

}