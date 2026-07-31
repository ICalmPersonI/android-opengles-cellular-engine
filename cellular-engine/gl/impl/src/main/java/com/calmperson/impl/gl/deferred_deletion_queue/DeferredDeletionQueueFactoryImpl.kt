package com.calmperson.impl.gl.deferred_deletion_queue

import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueueFactory

object DeferredDeletionQueueFactoryImpl : DeferredDeletionQueueFactory {
    override fun create(): DeferredDeletionQueue {
        return DeferredDeletionQueueImpl()
    }
}