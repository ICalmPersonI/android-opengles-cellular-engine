package com.calmperson.api.gl.off_render_processor

import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTask
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorRepeatableTask
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import java.util.UUID
/**
 * Off-render context processor. Public methods automatically switch into [OffRenderGlContextScope].
 *
 * Tasks of type [OffRenderProcessorRepeatableTask] have the lowest priority.
 *
 * This processor functions as a GPU task scheduler:
 *
 * 1. Each task must create a fence. The processor executes [OffRenderProcessorTask.begin] first, which performs
 *    the task logic, and then creates the fence.
 * 2. While the fence is null, the processor considers the task idle and attempts to call [OffRenderProcessorTask.begin] and create the fence each time the task is encountered in the loop.
 *    - If fence creation fails, the task remains in Idle indefinitely.
 *    - This is generally safe under processor control, but may occur if public methods
 *      of [OffRenderProcessorTask] are invoked manually. These methods are intended to be used only by processor.
 *      Calling it manually may lead to undefined behavior.
 * 3. On each iteration, the processor checks tasks in the queues:
 *    - If a task's fence is complete, it calls `onEnd` and removes the task from the queue.
 *    - If the task is a [OffRenderProcessorRepeatableTask] and still active, it is re-pushed
 *      to the end of the queue.
 * 4. The processor does not block or wait for tasks. It only polls tasks to check their
 *    status and perform the appropriate actions.
 * 5. If all tasks are complete and all queues are empty, the compute loop terminates.
 *    - Calling `pushTask(queueId: Long, task: Task)` creates a queue if none exists for the given `queueId` and starts the compute loop if it is inactive.
 *
 * @see [OffRenderGlContextScope]
 * @see [OffRenderProcessorTask]
 * @see [OffRenderProcessorRepeatableTask]
 */
interface OffRenderProcessor {
    /**
     * Scales the processor's delay. This is the delay after polling all [OffRenderProcessorTask].
     *
     * @see [OffRenderProcessorTask]
     */
    suspend fun scaleDelay(scaleFactor: Float)

    /**
     * Pushes a [OffRenderProcessorTask] into the queue with the specified `queueId`.
     * If no queue exists for this `queueId`, a new one is created.
     * If the compute loop is inactive, it will start automatically.
     *
     * [OffRenderProcessorRepeatableTask] has the lowest priority.
     * Repeatable tasks are pushed to the end of the queue and will be re-pushed
     * to the end each time while they remain active.
     *
     * @see [OffRenderProcessorTask]
     * @see [OffRenderProcessorRepeatableTask]
     */
    suspend fun pushTask(queueId: Long, task: OffRenderProcessorTask)

    /**
     * Makes a [OffRenderProcessorTask] inactive. The [OffRenderProcessorTask] will be removed on the next compute tick.
     *
     * @see [OffRenderProcessorTask]
     */
    suspend fun cancelTask(id: UUID)

    /**
     * Checks if the [OffRenderProcessorTask] is active.
     *
     * @see [OffRenderProcessorTask]
     */
    suspend fun isTaskActive(id: UUID): Boolean


    /**
     * Shuts down a task queue and waits until all pending tasks are completed.
     *
     * Repeating tasks will be stopped after the current queue position is reached.
     * The last tick of a repeating task may either be executed or skipped depending
     * on the current queue state.
     *
     * The [onComplete] callback is invoked when the queue becomes empty and no tasks
     * from this queue are being executed anymore. At this point it is safe to release
     * resources used exclusively by tasks from this queue.
     *
     * Resources used by tasks are not managed by the queue and must be released by
     * the component that created or scheduled those tasks.
     */
    suspend fun shutdownQueue(queueId: Long, onComplete: suspend () -> Unit)

    /**
     * Releases internal execution mechanisms.
     *
     * This method does not release resources used by tasks executed in queues.
     * Any resources created for task execution must be released by the component
     * that created or scheduled those tasks.
     *
     * All task queues must be shutdown before calling this method.
     * If any queue still exists and has not been shutdown, this method throws
     * IllegalStateException.
     */
    suspend fun release()
}