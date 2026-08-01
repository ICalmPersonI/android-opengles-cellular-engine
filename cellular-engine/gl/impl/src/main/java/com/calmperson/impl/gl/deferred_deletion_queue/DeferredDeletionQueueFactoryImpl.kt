package com.calmperson.impl.gl.deferred_deletion_queue

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueueFactory

object DeferredDeletionQueueFactoryImpl : DeferredDeletionQueueFactory {
    override fun create(
        onRenderGlContextScope: OnRenderGlContextScope,
        offRenderGlContextScope: OffRenderGlContextScope
    ): DeferredDeletionQueue {
        return DeferredDeletionQueueImpl(
            onRenderGlContextScope = onRenderGlContextScope,
            offRenderGlContextScope = offRenderGlContextScope
        )
    }
}