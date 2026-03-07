package com.calmperson.api.gl.off_render_processor

import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTask
import java.util.UUID

interface OffRenderProcessor {

    suspend fun scaleDelay(scaleFactor: Float)
    suspend fun pushTask(queueId: Long, task: OffRenderProcessorTask)
    suspend fun cancelTask(id: UUID)
    suspend fun isTaskActive(id: UUID): Boolean
    suspend fun release()
}