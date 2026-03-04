package com.calmperson.api.gl.off_render_processor.task

import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.fence.Fence
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.geomenty.FullscreenQuad
import com.calmperson.api.gl.off_render_processor.metric.OffRenderProcessorMetricBroadcast
import java.util.UUID

internal class OffRenderProcessorTaskQueue(
    private val id: Long,
    private val isTaskActive : HashMap<UUID, Boolean>,
    private val fullscreenQuad: FullscreenQuad,
    private val fbo: FrameBufferObject,
    private val gl3: Gl3,
    private val fenceFactory: () -> Fence,
    private val metricBroadcast: OffRenderProcessorMetricBroadcast,
) {
    private val deque = ArrayDeque<OffRenderProcessorTask>()
    private var current: OffRenderProcessorTask? = null

    fun push(task: OffRenderProcessorTask) {
        if (task is OffRenderProcessorRepeatableTask) {
            deque.addLast(task)
        } else {
            deque.addFirst(task)
        }
    }

    suspend fun compute() {
        if (current == null) {
            if (deque.isEmpty()) return
            current = deque.removeFirst()
        }

        current?.let { task ->
            if (task.isComplete()) {
                task.onEnd()
                metricBroadcast.publish(
                    queueId = id,
                    taskId = task.id,
                    name = task::class.simpleName ?: "",
                    executionTime = task.startTimestamp?.let { System.currentTimeMillis() - it } ?: 0L
                )
                current = null
                if (task is OffRenderProcessorRepeatableTask) {
                    val isActive = isTaskActive[task.id] ?: false
                    if (isActive) {
                        deque.addLast(task)
                        return
                    }
                }
                isTaskActive.remove(task.id)
                task.destroy()
            } else if (task.isIdle()) {
                task.begin(fbo, fullscreenQuad, gl3, fenceFactory)
            }
        }


    }

    fun isEmpty(): Boolean {
        return current == null && deque.isEmpty()
    }

}