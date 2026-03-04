package com.calmperson.api.gl.off_render_processor.metric

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

abstract class OffRenderProcessorMetricBroadcast {

    private class Subscriber(
        val update: (queueId: Long, taskId: UUID, name: String, executionTime: Long) -> Unit,
    )

    private val subscribes = ConcurrentHashMap<UUID, Subscriber>()

    fun subscribe(update: (queueId: Long, taskId: UUID, name: String, executionTime: Long) -> Unit): UUID {
        val id = UUID.randomUUID()
        subscribes[id] = Subscriber(update)
        return id
    }

    fun unsubscribe(id: UUID) {
        subscribes.remove(id)
    }

    internal fun publish(queueId: Long, taskId: UUID, name: String, executionTime: Long) {
        for (sub in subscribes.values) {
            sub.update(queueId, taskId, name, executionTime)
        }
    }

}