package com.calmperson.api.gl.session

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.context.OffRenderGlContext
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor

/**
 * A container controlled by [GlSession] during its lifecycle.
 *
 * @see [GlSession]
 */
interface GlSessionModule {

    suspend fun create(
        onRenderGlContext: OnRenderGlContext,
        offRenderGlContext: OffRenderGlContext,
        onRenderGlContextScope: OnRenderGlContextScope,
        offRenderGlContextScope: OffRenderGlContextScope,
        offRenderProcessor: OffRenderProcessor
    )

    suspend fun destroy(
        onRenderGlContextScope: OnRenderGlContextScope,
        offRenderGlContextScope: OffRenderGlContextScope,
    )
}