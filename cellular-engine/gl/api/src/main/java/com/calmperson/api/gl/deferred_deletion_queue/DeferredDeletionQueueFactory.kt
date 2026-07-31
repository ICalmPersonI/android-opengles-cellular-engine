package com.calmperson.api.gl.deferred_deletion_queue

interface DeferredDeletionQueueFactory {
    fun create(): DeferredDeletionQueue
}