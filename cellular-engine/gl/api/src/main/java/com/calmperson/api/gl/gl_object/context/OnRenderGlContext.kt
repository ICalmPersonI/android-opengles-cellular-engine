package com.calmperson.api.gl.gl_object.context

import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope

/**
 * [OnRenderGlContext] is the main context for on-screen rendering.
 * [OffRenderGlContext] is a sub-context of [OnRenderGlContext] and shares resources with it.
 *
 * To initialize the context, call [initialize] in [OnRenderGlContextScope].
 *
 * [initialize] performs the full initialization pipeline:
 * ```
 * fun initialize(surface: Any) {
 *     initializeContext()
 *     setSurface(surface)
 *     makeContextCurrent()
 * }
 * ```
 *
 * @see [OffRenderGlContext]
 * @see [OnRenderGlContextScope]
 */
interface OnRenderGlContext {

    /**
     * To initialize the context, call [initialize] in [OnRenderGlContextScope].
     * @param surface the render surface. The instance depends on the platform.
     * For example, on Android it is `SurfaceView.surface`.
     *
     * @see [OnRenderGlContextScope]
     */
    fun initialize(surface: Any)

    /**
     * Swaps the front and back buffers, presenting the rendered frame on the surface.
     *
     * This method must only be invoked within [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     */
    fun eglSwapBuffers()

    /**
     * Should be called before [OffRenderGlContext] destruction.
     *
     * @see [OffRenderGlContext]
     */
    fun destroy()
}