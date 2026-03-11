package com.calmperson.impl.gl.off_render_processor

import android.util.Log
import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.gl_object.fence.Fence
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTask
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import java.util.UUID

internal class OffRenderProcessorImpl(
    private val offRenderGlContextScope: OffRenderGlContextScope,
    glObjectAllocator: GlObjectAllocator,
) : OffRenderProcessor {

    private companion object {
        private val TAG = OffRenderProcessorImpl::class.simpleName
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

    override suspend fun scaleDelay(scaleFactor: Float) = withContext(offRenderGlContextScope.coroutineContext) {
        if (scaleFactor !in DELAY_SCALE_FACTOR_RANGE) {
            return@withContext
        }
        delayMs = (BASE_DELAY * scaleFactor).toLong()
    }

    override suspend fun pushTask(queueId: Long, task: OffRenderProcessorTask) = withContext(offRenderGlContextScope.coroutineContext) {
        if (queues[queueId] == null) {
            createQueue(queueId)
        }

        queues[queueId]?.push(task)
        isTaskActive[task.id] = true

        if (job == null || job!!.isCompleted) {
            job = startLoop()
        }
    }

    override suspend fun cancelTask(id: UUID): Unit = withContext(offRenderGlContextScope.coroutineContext) {
        isTaskActive.remove(id)
    }

    override suspend fun isTaskActive(id: UUID): Boolean = withContext(offRenderGlContextScope.coroutineContext) {
        return@withContext isTaskActive[id] ?: false
    }

    override suspend fun release(): Unit = withContext(offRenderGlContextScope.coroutineContext) {
        // Mark all tasks as inactive
        for (id in isTaskActive.keys) {
            isTaskActive[id] = false
        }
        // Release all queues
        for ((_, queue) in queues) {
            queue.release()
        }
        // After all queues are released, we can be sure that the compute loop,
        // if active, is ready to be finished
        job?.cancelAndJoin()

        fullscreenQuad.destroy()
        fbo.destroy()

        Log.i(TAG, "Has been released.")
    }

    private fun createQueue(id: Long) {
        if (queues[id] != null) return

        queues[id] = OffRenderProcessorTaskQueue(
            id = id,
            isTaskActive = isTaskActive,
            fullscreenQuad = fullscreenQuad,
            fbo = fbo,
            gl3 = gl3,
            fenceFactory = fenceFactory
        )
    }

    /**
     * The logic is simple: it works like a real processor. The `delayMs` parameter
     * can be considered the tick rate, as the processor polls all current tasks
     * in all queues during each tick.
     *
     * If all queues are empty, the compute loop terminates.
     * The next time a task is pushed, `pushTask()` restarts the compute loop.
     */
    private fun startLoop(): Job = offRenderGlContextScope.launch {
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
                queue.execute()
                breakLoop = false

            }

            if (breakLoop) break

            yield()
            delay(delayMs)
        }

    }

}