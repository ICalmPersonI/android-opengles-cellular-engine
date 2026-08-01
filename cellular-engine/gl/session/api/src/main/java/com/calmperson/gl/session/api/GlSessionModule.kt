package com.calmperson.gl.session.api

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.gl_object.context.GlContextStatus
import com.calmperson.api.gl.gl_object.context.OffRenderGlContext
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import kotlinx.coroutines.flow.MutableSharedFlow

/**
 * A container controlled by [GlSession] during its lifecycle.
 *
 * @see [GlSession]
 */
interface GlSessionModule {

    /**
     * This function is intended for use by [GlSession]. It must only be implemented and never called directly.
     *
     * @see [GlSession]
     */
    suspend fun create(
        onRenderGlContext: OnRenderGlContext,
        offRenderGlContext: OffRenderGlContext,
        onRenderGlContextScope: OnRenderGlContextScope,
        offRenderGlContextScope: OffRenderGlContextScope,
        offRenderProcessor: OffRenderProcessor,
        deferredDeletionQueue: DeferredDeletionQueue,
        contextStatusSharedFlow: MutableSharedFlow<GlContextStatus>
    )

    /**
     * This function is intended for use by [GlSession]. It must only be implemented and never called directly.
     *
     * @see [GlSession]
     */
    suspend fun destroy(
        onRenderGlContextScope: OnRenderGlContextScope,
        offRenderGlContextScope: OffRenderGlContextScope,
    )
}