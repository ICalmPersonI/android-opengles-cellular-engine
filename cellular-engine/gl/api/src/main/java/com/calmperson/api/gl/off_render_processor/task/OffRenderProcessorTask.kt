package com.calmperson.api.gl.off_render_processor.task

import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.fence.Fence
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import java.util.UUID
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * All methods in this class are intended to be used exclusively by [OffRenderProcessor].
 * Calling them manually may result in unexpected behavior.
 *
 * To use this task system:
 *
 * 1. Implement your task logic in a subclass.
 * 2. Enqueue the task in [OffRenderProcessor].
 *
 * That's all.
 *
 * The task progresses from [TaskState.Idle] to [TaskState.Processing] and finally
 * to [TaskState.Complete] as its GPU work is submitted and completed.
 *
 * Completed tasks are removed from the queue. Repeatable tasks are re-enqueued
 * at the end of the queue.
 *
 * Call `release()` when the task is permanently removed from the queue to free
 * any GL resources associated with it.
 *
 * @see [OffRenderProcessor]
 */

@OptIn(ExperimentalUuidApi::class)
abstract class OffRenderProcessorTask(val id: Uuid) {

    private var fence: Fence? = null
    private var _startTimestamp: Long? = null
    private var _state: TaskState = TaskState.Idle


    /**
     * Timestamp used to measure the time between fence creation and completion.
     * Set in createFence(), cleared in destroyFence().
     */
    val startTimestamp: Long
        get() = _startTimestamp ?: throw IllegalStateException("${this::class.simpleName ?: "Undefine task"} has not been started yet")

    val state: TaskState
        get() = _state

    /**
     * Main task body. GPU work should be implemented here.
     * Intended to be used only by [OffRenderProcessor]. Calling it manually may lead to undefined behavior.
     *
     * @see [OffRenderProcessor]
     */
    abstract fun begin(fbo: FrameBufferObject, fullscreenQuad: FullscreenQuad, gl3: Gl3)

    /**
     * Called when the fence is reached, meaning the GPU work started in begin() has completed.
     * Intended to be used only by [OffRenderProcessor]. Calling it manually may lead to undefined behavior.
     *
     * @see [OffRenderProcessor]
     */
    abstract fun onEnd()

    /**
     * Creates a fence and records the [startTimestamp].
     * Intended to be used only by [OffRenderProcessor]. Calling it manually may lead to undefined behavior.
     *
     * @see [OffRenderProcessor]
     */
    fun createFence(fenceFactory: () -> Fence) {
        _startTimestamp = System.currentTimeMillis()
        fence = fenceFactory.invoke()
    }

    /**
     * Destroys the fence when the task is complete and clears [startTimestamp].
     * Intended to be used only by [OffRenderProcessor]. Calling it manually may lead to undefined behavior.
     *
     * @see [OffRenderProcessor]
     */
    fun destroyFence() {
        _startTimestamp = null
        fence?.destroy()
        fence = null
    }

    fun updateState() {
        val isComplete = fence?.isComplete() ?: false
        this._state = when {
            isComplete -> TaskState.Complete
            fence != null -> TaskState.Processing
            else -> TaskState.Idle
        }
    }

    /**
     * Releases GL resources if required.
     * Intended to be used only by [OffRenderProcessor]. Calling it manually may lead to undefined behavior.
     *
     * @see [OffRenderProcessor]
     */
    open fun release() {
        fence?.destroy()
    }
}