package com.calmperson.impl.gl.off_render_processor

import android.util.Log
import com.calmperson.api.gl.coroutine_scope.GlContextScope
import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.factory.GlObjectFactory
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.gl_object.fence.Fence
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTask
import java.util.UUID

internal class OffRenderProcessorImpl(
    private val offRenderGlContextScope: OffRenderGlContextScope,
    glObjectFactory: GlObjectFactory
) : OffRenderProcessor {

    private companion object {
        private val TAG = OffRenderProcessorImpl::class.simpleName

        private const val DEFAULT_DELAY = 0L
        private const val FACTOR_SCALE = 100f
    }

    private val fullscreenQuad: FullscreenQuad = glObjectFactory.createFullScreenQuad()
    private val fbo: FrameBufferObject = glObjectFactory.createFrameBufferObject()
    private val gl3: Gl3 = glObjectFactory.getGl3()
    private val fenceFactory: () -> Fence = { glObjectFactory.createFence() }

    private val isTaskActive = HashMap<UUID, Boolean>()
    private val queueExecutionDelay = HashMap<Long, QueueExecutionDelay>()
    private val queues = HashMap<Long, OffRenderProcessorTaskQueue>()

    override suspend fun getDelayScaleFactor(queueId: Long): Float = offRenderGlContextScope.execute {
        val rawValue = queueExecutionDelay.computeIfAbsent(queueId) { _ ->
            QueueExecutionDelay(DEFAULT_DELAY)
        }.value

        val factor = (rawValue - offRenderGlContextScope.minDelayMs).toFloat() / FACTOR_SCALE
        return@execute factor.coerceIn(0.0f, 1.0f)
    }

    override suspend fun setDelayScaleFactor(queueId: Long, factor: Float) = offRenderGlContextScope.execute {
        val delay = queueExecutionDelay.computeIfAbsent(queueId) { _ ->
            QueueExecutionDelay(DEFAULT_DELAY)
        }

        val clampedFactor = factor.coerceIn(0.0f, 1.0f)
        delay.value = offRenderGlContextScope.minDelayMs + (clampedFactor * FACTOR_SCALE).toLong()
    }

    override suspend fun pushTask(queueId: Long, task: OffRenderProcessorTask) = offRenderGlContextScope.execute {
        if (queues[queueId] == null) {
            createQueue(queueId)
        }

        queues[queueId]?.push(task)
        isTaskActive[task.id] = true

        if (!offRenderGlContextScope.isMainLoopActive()) {
            fullscreenQuad.bind()
            fbo.bind()

            startLoop()
        }
    }

    override suspend fun cancelTask(id: UUID): Unit = offRenderGlContextScope.execute {
        isTaskActive.remove(id)
    }

    override suspend fun isTaskActive(id: UUID): Boolean = offRenderGlContextScope.execute {
        return@execute isTaskActive[id] ?: false
    }

    override suspend fun shutdownQueue(
        queueId: Long,
        onComplete: () -> Unit
    ): Unit = offRenderGlContextScope.execute {
        val queue = queues[queueId]

        if (queue == null) {
            onComplete.invoke()
            return@execute
        }

        queue.shutdown(onComplete)
    }

    override suspend fun release(): Unit = offRenderGlContextScope.execute {
        if (queues.isNotEmpty()) {
            throw IllegalStateException(
                "Cannot release while task queues are not shutdown. " +
                    "Each queue must be shutdown by the code that created it using shutdown(queueId: Long)."
            )
        }

        queueExecutionDelay.clear()
        isTaskActive.clear()

        offRenderGlContextScope.deferredDeletionQueue.enqueue(fullscreenQuad, fbo)

        Log.i(TAG, "Has been released.")
    }

    private fun createQueue(id: Long) {
        if (queues[id] != null) return

        queues[id] = OffRenderProcessorTaskQueue(
            id = id,
            isTaskActive = isTaskActive,
            executionDelay = queueExecutionDelay.computeIfAbsent(id) { _ -> QueueExecutionDelay(DEFAULT_DELAY) },
            fullscreenQuad = fullscreenQuad,
            fbo = fbo,
            gl3 = gl3,
            fenceFactory = fenceFactory
        )
    }

    private fun startLoop() {
        if (offRenderGlContextScope.isMainLoopActive()) throw IllegalStateException()

        offRenderGlContextScope.startMainLoop {
            var loopStatus: GlContextScope.MainLoopStatus = GlContextScope.MainLoopStatus.Interrupt

            val iterator = queues.iterator()
            while (iterator.hasNext()) {

                val (_, queue) = iterator.next()
                if (queue.isEmpty()) {
                    queue.release()
                    iterator.remove()
                    continue
                }

                queue.execute()
                loopStatus = GlContextScope.MainLoopStatus.Ok
            }

            return@startMainLoop loopStatus
        }

    }

}