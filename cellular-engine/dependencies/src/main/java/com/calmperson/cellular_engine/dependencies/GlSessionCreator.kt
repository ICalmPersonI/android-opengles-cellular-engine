package com.calmperson.cellular_engine.dependencies

import com.calmperson.api.gl.coroutine_scope.GlContextScopeFactory
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueueFactory
import com.calmperson.api.gl.gl_object.context.GlContextFactory
import com.calmperson.api.gl.off_render_processor.OffRenderProcessorFactory
import com.calmperson.gl.session.api.GlSession
import com.calmperson.gl.session.api.GlSessionModule

interface GlSessionCreator {
    fun create(
        glContextFactory: GlContextFactory,
        glContextScopeFactory: GlContextScopeFactory,
        offRenderProcessorFactory: OffRenderProcessorFactory,
        deferredDeletionQueueFactory: DeferredDeletionQueueFactory,
        modules: List<GlSessionModule>
    ): GlSession
}