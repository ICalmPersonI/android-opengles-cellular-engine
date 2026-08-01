package com.calmperson.impl.gl.off_render_processor

import android.util.Log
import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.factory.GlObjectFactory
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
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
    glObjectFactory: GlObjectFactory,
    private val deferredDeletionQueue: DeferredDeletionQueue
) : OffRenderProcessor {

    private companion object {
        private val TAG = OffRenderProcessorImpl::class.simpleName
        private const val BASE_DELAY = 10L
        private val DELAY_SCALE_FACTOR_RANGE = 1f..10f
    }

    private val fullscreenQuad: FullscreenQuad = glObjectFactory.createFullScreenQuad()
    private val fbo: FrameBufferObject = glObjectFactory.createFrameBufferObject()
    private val gl3: Gl3 = glObjectFactory.getGl3Object()
    private val fenceFactory: () -> Fence = { glObjectFactory.createFence() }

    private val isTaskActive = HashMap<UUID, Boolean>()
    private val queues = HashMap<Long, OffRenderProcessorTaskQueue>()
    private var loopJob: Job? = null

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

        if (loopJob == null || loopJob!!.isCompleted) {
            loopJob = startLoop()
        }
    }

    override suspend fun cancelTask(id: UUID): Unit = withContext(offRenderGlContextScope.coroutineContext) {
        isTaskActive.remove(id)
    }

    override suspend fun isTaskActive(id: UUID): Boolean = withContext(offRenderGlContextScope.coroutineContext) {
        return@withContext isTaskActive[id] ?: false
    }

    override suspend fun shutdownQueue(
        queueId: Long,
        onComplete: suspend () -> Unit
    ): Unit = withContext(offRenderGlContextScope.coroutineContext) {
        val queue = queues[queueId]

        if (queue == null) {
            onComplete.invoke()
            return@withContext
        }

        queue.shutdown(onComplete)
    }

    override suspend fun release() {
        if (queues.isNotEmpty()) {
            throw IllegalStateException(
                "Cannot release while task queues are not shutdown. " +
                    "Each queue must be shutdown by the code that created it using shutdown(queueId: Long)."
            )
        }

        loopJob?.cancelAndJoin()

        deferredDeletionQueue.enqueue(DeferredDeletionQueue.QueueType.OffRender, fullscreenQuad)
        deferredDeletionQueue.enqueue(DeferredDeletionQueue.QueueType.OffRender, fbo)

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
     * The logic is simple: it works like a real processor. The [delayMs] parameter
     * can be considered the tick rate, as the processor polls all current tasks
     * in all queues during each tick.
     *
     * If all queues are empty, the compute loop terminates.
     * The next time a task is pushed, [pushTask] restarts the compute loop.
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
                    queue.release()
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