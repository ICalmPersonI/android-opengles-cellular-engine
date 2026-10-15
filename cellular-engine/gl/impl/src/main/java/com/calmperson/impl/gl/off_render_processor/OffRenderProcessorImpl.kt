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
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorRepeatableTask
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTask
import com.calmperson.impl.gl.off_render_processor.OffRenderProcessorTaskQueue.ExecutionResult.*
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class, ExperimentalAtomicApi::class)
internal class OffRenderProcessorImpl(
    private val offRenderGlContextScope: OffRenderGlContextScope,
    glObjectFactory: GlObjectFactory
) : OffRenderProcessor {

    private companion object {
        private val TAG = OffRenderProcessorImpl::class.simpleName
    }

    private val fullscreenQuad: FullscreenQuad = glObjectFactory.createFullScreenQuad()
    private val fbo: FrameBufferObject = glObjectFactory.createFrameBufferObject()
    private val gl3: Gl3 = glObjectFactory.getGl3()
    private val fenceFactory: () -> Fence = { glObjectFactory.createFence() }

    private val isRepeatableTaskActive = HashMap<Uuid, Boolean>()

    private val repeatableTaskDelayMs: AtomicLong = AtomicLong(0L)
    private var queue: OffRenderProcessorTaskQueue? = null

    override suspend fun pushTask(task: OffRenderProcessorTask) = offRenderGlContextScope.execute {
        if (queue == null) {
            createQueue()
        }

        queue?.push(task)
        if (task is OffRenderProcessorRepeatableTask) {
            isRepeatableTaskActive[task.id] = true
        }

        if (!offRenderGlContextScope.isMainLoopActive()) {
            fullscreenQuad.bind()
            fbo.bind()

            startLoop()
        }
    }

    override suspend fun cancelRepeatableTask(id: Uuid): Unit = offRenderGlContextScope.execute {
        isRepeatableTaskActive.remove(id)
    }

    override suspend fun isRepeatableTaskActive(id: Uuid): Boolean = offRenderGlContextScope.execute {
        return@execute isRepeatableTaskActive[id] ?: false
    }

    override fun setRepeatableTaskDelay(ms: Long) {
        repeatableTaskDelayMs.store(ms)
    }

    override suspend fun shutdown(onComplete: () -> Unit): Unit = offRenderGlContextScope.execute {
        if (queue == null) {
            onComplete.invoke()
            return@execute
        }

        queue?.shutdown(onComplete)
    }

    override suspend fun release(): Unit = offRenderGlContextScope.execute {
        if (queue != null) {
            throw IllegalStateException(
                "Cannot release while task queues are not shutdown. " +
                    "Each queue must be shutdown by the code that created it using shutdown()."
            )
        }

        isRepeatableTaskActive.clear()

        offRenderGlContextScope.deferredDeletionQueue.enqueue(fullscreenQuad, fbo)

        Log.i(TAG, "Has been released.")
    }

    private fun createQueue() {
        if (queue != null) return

        queue = OffRenderProcessorTaskQueue(
            isRepeatableTaskActive = isRepeatableTaskActive,
            fullscreenQuad = fullscreenQuad,
            fbo = fbo,
            gl3 = gl3,
            fenceFactory = fenceFactory
        )
    }

    private fun startLoop() {
        if (offRenderGlContextScope.isMainLoopActive()) throw IllegalStateException()

        offRenderGlContextScope.startMainLoop {

            queue?.let {
                return@startMainLoop when (it.execute()) {
                    is QueueEmpty -> {
                        it.release()
                        queue = null
                        GlContextScope.INTERRUPT
                    }
                    is RepeatableTaskStarted -> repeatableTaskDelayMs.load()
                    else -> GlContextScope.CONTINUE
                }
            }

            return@startMainLoop GlContextScope.INTERRUPT
        }

    }

}