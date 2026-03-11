package com.calmperson.api.gl.off_render_processor.task

import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.fence.Fence
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import java.util.UUID


/**
 * All methods in this class are intended to be used only by [OffRenderProcessor].
 * Calling them manually may lead to undefined behavior.
 *
 * To use this task system:
 * 1. Implement your own task logic in a subclass.
 * 2. Push the task into [OffRenderProcessor].
 * That’s all.
 *
 * ### [OffRenderProcessorTask] Lifecycle
 *
 * 1. **Idle**
 *    - `fence == null`
 *    - Processor calls `begin()` to execute the task and create the fence.
 *    - Task remains idle indefinitely if fence creation fails.
 *
 * 2. **GPU Submitted**
 *    - `begin()` executed, fence successfully created.
 *    - Task is submitted to the GPU.
 *
 * 3. **Executing**
 *    - `task.isComplete() == false`
 *    - Task remains in queue; processor polls its status in subsequent iterations.
 *
 * 4. **Complete**
 *    - `task.isComplete() == true`
 *    - Task removed from queue; if repeatable, re-pushed to the end of the queue.
 *
 * 5. **Finished**
 *    - Call `task.release()` to free any GL resources associated with the task.
 *
 * @see [OffRenderProcessor]
 */
abstract class OffRenderProcessorTask(
    val id: UUID,
    private var fence: Fence? = null,
    private var _startTimestamp: Long? = null,
) {

    /**
     * Timestamp used to measure the time between fence creation and completion.
     * Set in createFence(), cleared in destroyFence().
     */
    val startTimestamp: Long?
        get() = _startTimestamp

    /**
     * Main task body. GPU work should be implemented here.
     * Intended to be used only by [OffRenderProcessor]. Calling it manually may lead to undefined behavior.
     *
     * @see [OffRenderProcessor]
     */
    abstract suspend fun begin(fbo: FrameBufferObject, fullscreenQuad: FullscreenQuad, gl3: Gl3)

    /**
     * Called when the fence is reached, meaning the GPU work started in begin() has completed.
     * Intended to be used only by [OffRenderProcessor]. Calling it manually may lead to undefined behavior.
     *
     * @see [OffRenderProcessor]
     */
    abstract suspend fun onEnd()

    /**
     * Creates a fence and records the start timestamp.
     * Intended to be used only by [OffRenderProcessor]. Calling it manually may lead to undefined behavior.
     *
     * @see [OffRenderProcessor]
     */
    fun createFence(fenceFactory: () -> Fence) {
        _startTimestamp = System.currentTimeMillis()
        fence = fenceFactory.invoke()
    }

    /**
     * Destroys the fence when the task is complete and clears the timestamp.
     * Intended to be used only by [OffRenderProcessor]. Calling it manually may lead to undefined behavior.
     *
     * @see [OffRenderProcessor]
     */
    fun destroyFence() {
        _startTimestamp = null
        fence?.destroy()
        fence = null
    }

    /**
     * Returns true if the GPU has reached the fence.
     */
    fun isComplete(): Boolean {
        return fence?.isComplete() ?: false
    }

    /**
     * If the fence is null, the task is idle and ready to start.
     */
    fun isIdle(): Boolean {
        return fence == null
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