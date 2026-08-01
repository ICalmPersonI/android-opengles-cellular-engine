package com.calmperson.api.gl.off_render_processor

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue

interface OffRenderProcessorFactory {
    fun create(
        offRenderGlContextScope: OffRenderGlContextScope,
        deferredDeletionQueue: DeferredDeletionQueue
    ): OffRenderProcessor
}