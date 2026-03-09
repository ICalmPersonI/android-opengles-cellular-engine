package com.calmperson.impl.gl.off_render_processor

import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.fence.Fence
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorRepeatableTask
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTask
import java.util.UUID

internal class OffRenderProcessorTaskQueue(
    private val id: Long,
    private val isTaskActive : HashMap<UUID, Boolean>,
    private val fullscreenQuad: FullscreenQuad,
    private val fbo: FrameBufferObject,
    private val gl3: Gl3,
    private val fenceFactory: () -> Fence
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

    fun release() {
        for (task in deque) {
            task.destroy()
        }
    }

}