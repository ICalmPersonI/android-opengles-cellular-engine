package com.calmperson.api.gl.deferred_deletion_queue

import com.calmperson.api.gl.gl_object.GlObject

interface DeferredDeletionQueue {

    sealed interface QueueType {
        object OnRender : QueueType
        object OffRender : QueueType
    }

    suspend fun enqueue(queueType: QueueType, vararg glObject: GlObject)
    suspend fun flush()
}