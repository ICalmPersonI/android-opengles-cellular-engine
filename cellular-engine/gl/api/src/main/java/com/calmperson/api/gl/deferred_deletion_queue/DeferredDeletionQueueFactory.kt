package com.calmperson.api.gl.deferred_deletion_queue

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope

interface DeferredDeletionQueueFactory {
    fun create(
        onRenderGlContextScope: OnRenderGlContextScope,
        offRenderGlContextScope: OffRenderGlContextScope
    ): DeferredDeletionQueue
}