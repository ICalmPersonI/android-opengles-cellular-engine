package com.calmperson.api.gl.gl_object.context

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor

/**
 * [OffRenderGlContext] is the main context for off-screen rendering.
 * This is typically used for GPU-based compute, especially for [OffRenderProcessor].
 * [OffRenderGlContext] is a sub-context of [OnRenderGlContext] and shares resources with it.
 *
 * To initialize the context, call [initialize] in [OffRenderGlContextScope].
 *
 * @see [OnRenderGlContext]
 * @see [OffRenderGlContextScope]
 * @see [OffRenderProcessor]
 */
interface OffRenderGlContext {

    /**
     * Initializes the context and makes the calling thread current for this context.
     *
     * This context has a restricted scope: it must be initialized within [OffRenderGlContextScope].
     *
     * It should be called after [OnRenderGlContext] initialization.
     *
     * @see [OnRenderGlContext]
     * @see [OffRenderGlContextScope]
     */
    fun initialize(onRenderGlContext: OnRenderGlContext)

    /**
     * Should be called before [OnRenderGlContext] destruction.
     *
     * @see [OnRenderGlContext]
     */
    fun destroy()
}