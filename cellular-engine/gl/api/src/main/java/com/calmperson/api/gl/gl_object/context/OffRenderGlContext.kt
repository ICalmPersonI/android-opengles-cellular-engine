package com.calmperson.api.gl.gl_object.context

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor

/**
 * [OffRenderGlContext] is the main context for off-screen rendering.
 * This is typically used for GPU-based compute, especially for [OffRenderProcessor].
 * [OffRenderGlContext] is a sub-context of [OnRenderGlContext] and shares resources with it.
 *
 * To initialize the context, call `initialize(onRenderGlContext: OnRenderGlContext)` in [OffRenderGlContextScope].
 *
 * `initialize()` performs the full initialization pipeline:
 * ```
 * fun initialize(onRenderGlContext: OnRenderGlContext) {
 *     initializeContext()
 *     makeContextCurrent()
 * }
 * ```
 *
 * @see [OnRenderGlContext]
 * @see [OffRenderGlContextScope]
 * @see [OffRenderProcessor]
 */
interface OffRenderGlContext {

    /**
     * To initialize the context, call `initialize(onRenderGlContext: OnRenderGlContext)` in [OffRenderGlContextScope].
     * It should be called after [OnRenderGlContext] initialization.
     *
     * @see [OnRenderGlContext]
     * @see [OffRenderGlContextScope]
     */
    fun initialize(onRenderGlContext: OnRenderGlContext)

    /**
     * Should be called after [OnRenderGlContext] destruction.
     *
     * @see [OnRenderGlContext]
     */
    fun destroy()
}