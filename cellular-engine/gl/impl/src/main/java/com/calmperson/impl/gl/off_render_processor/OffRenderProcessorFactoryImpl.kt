package com.calmperson.impl.gl.off_render_processor

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.api.gl.off_render_processor.OffRenderProcessorFactory
import com.calmperson.impl.gl.gl_object.factory.GlObjectFactoryImpl

object OffRenderProcessorFactoryImpl : OffRenderProcessorFactory {
    override fun create(
        offRenderGlContextScope: OffRenderGlContextScope,
        deferredDeletionQueue: DeferredDeletionQueue
    ): OffRenderProcessor {
        return OffRenderProcessorImpl(
            offRenderGlContextScope = offRenderGlContextScope,
            glObjectFactory = GlObjectFactoryImpl,
            deferredDeletionQueue = deferredDeletionQueue
        )
    }
}