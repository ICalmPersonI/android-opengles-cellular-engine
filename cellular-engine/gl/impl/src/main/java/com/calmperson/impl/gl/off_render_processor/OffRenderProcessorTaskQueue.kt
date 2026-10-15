package com.calmperson.impl.gl.off_render_processor

import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.fence.Fence
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorRepeatableTask
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTask
import com.calmperson.api.gl.off_render_processor.task.TaskState
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class OffRenderProcessorTaskQueue(
    private val isTaskActive : HashMap<Uuid, Boolean>,
    private val fullscreenQuad: FullscreenQuad,
    private val fbo: FrameBufferObject,
    private val gl3: Gl3,
    private val fenceFactory: () -> Fence
) {

    sealed interface ExecutionResult {
        object TaskStarted : ExecutionResult
        object RepeatableTaskStarted : ExecutionResult
        object RepeatableTaskRequeued : ExecutionResult
        object TaskProcessing : ExecutionResult
        object TaskCancelled : ExecutionResult
        object TaskCompleted : ExecutionResult
        object QueueEmpty : ExecutionResult
    }

    private val taskQueue = ArrayDeque<OffRenderProcessorTask>()
    private val repeatableTaskQueue = ArrayDeque<OffRenderProcessorRepeatableTask>()
    private var current: OffRenderProcessorTask? = null

    private var isShuttingDown = false
    private var onShutdownComplete: (() -> Unit)? = null

    /**
     * Push a [OffRenderProcessorTask] into the queue. [OffRenderProcessorRepeatableTask] tasks have lower priority and are added to the end of the queue.
     * @see [OffRenderProcessorTask]
     * @see [OffRenderProcessorRepeatableTask]
     */
    fun push(task: OffRenderProcessorTask) {
        if (task is OffRenderProcessorRepeatableTask) {
            repeatableTaskQueue.addLast(task)
        } else {
            taskQueue.addLast(task)
        }
    }

    /**
     * Execute the current [OffRenderProcessorTask].
     * If there is no current task, take one from the queue. If the queue is empty, interrupt the function.
     * [OffRenderProcessorRepeatableTask] tasks have the lowest priority. Each time a [OffRenderProcessorRepeatableTask] is completed and still active,
     * it is pushed to the end of the queue to allow other tasks to execute first in their order in the queue.
     * @see [OffRenderProcessorTask]
     * @see [OffRenderProcessorRepeatableTask]
     */
    fun execute(): ExecutionResult {
        // Take the task at the top of the queue. If the queue is empty, interrupt compute.
        if (current == null) {
            if (taskQueue.isEmpty() && repeatableTaskQueue.isEmpty()) {
                return ExecutionResult.QueueEmpty
            }
            current = if (taskQueue.isNotEmpty()) {
                taskQueue.removeFirst()
            } else {
                repeatableTaskQueue.removeFirst()
            }
        }

        val task = current ?: throw IllegalStateException()

        // If the task is inactive or removed from active tasks, interrupt compute.
        if (!(isTaskActive[task.id] ?: false)) {
            task.release()
            isTaskActive.remove(task.id)
            // Set null to take a new task on the next iteration
            current = null

            return ExecutionResult.TaskCancelled
        }

        when (task.updateState()) {
            TaskState.Complete -> {
                task.onEnd()

                task.destroyFence()

                // Set null to take a new task on the next iteration
                current = null
                // If the task is repeatable, push it to the end of the queue; non-repeatable tasks have higher priority
                if (task is OffRenderProcessorRepeatableTask) {
                    val isActive = isTaskActive[task.id] ?: false
                    // Do not requeue the task if it is inactive or removed from active tasks.
                    if (isActive) {
                        repeatableTaskQueue.addLast(task)
                        return ExecutionResult.RepeatableTaskRequeued
                    }
                }
                // When the task ends, remove it from the active task map
                isTaskActive.remove(task.id)
                // Release GL resources
                task.release()

                return ExecutionResult.TaskCompleted
            }

            TaskState.Idle -> {
                task.begin(fbo, fullscreenQuad, gl3)
                // After begin() creates fence to create a point where the GPU marks that
                // all previously submitted commands for this task are finished,
                // so the CPU can safely continue work without waiting for GPU results.
                task.createFence(fenceFactory)

                return if (task is OffRenderProcessorRepeatableTask) {
                    ExecutionResult.RepeatableTaskStarted
                } else {
                    ExecutionResult.TaskStarted
                }
            }

            TaskState.Processing -> return ExecutionResult.TaskProcessing
        }

    }

    fun isEmpty(): Boolean {
        return current == null && taskQueue.isEmpty() && repeatableTaskQueue.isEmpty()
    }

    fun shutdown(onComplete: () -> Unit) {
        this.isShuttingDown = true
        this.onShutdownComplete = onComplete
    }

    fun release() {
        if (!isEmpty()) throw IllegalStateException("Cannot release a non-empty queue")
        onShutdownComplete?.invoke()
    }

}