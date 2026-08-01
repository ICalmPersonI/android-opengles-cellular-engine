package com.calmperson.api.gl.gl_object.context

import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope

/**
 * [OnRenderGlContext] is the main context for on-screen rendering.
 * [OffRenderGlContext] is a sub-context of [OnRenderGlContext] and shares resources with it.
 *
 * To initialize the context, call [initialize] in [OnRenderGlContextScope].
 *
 * @see [OffRenderGlContext]
 * @see [OnRenderGlContextScope]
 */
interface OnRenderGlContext {

    /**
     * Initializes the context and makes the calling thread current for this context.
     *
     * This context has a restricted scope: it must be initialized within [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     */
    fun initialize()

    /**
     * Attaches the given surface.
     *
     * If the provided surface is the same as the currently attached one, this method is a no-op.
     * If a different surface is currently attached, it will be detached before the new one is attached.
     *
     * @param surface the surface to attach
     */
    fun attachSurface(surface: Any)

    /**
     * Detaches the currently attached surface.
     *
     * The surface is temporarily replaced with a PBuffer until a new surface is attached.
     */
    fun detachSurface()

    /**
     * Swaps the front and back buffers, presenting the rendered frame on the surface.
     *
     * This method must only be invoked within [OnRenderGlContextScope].
     *
     * If the GL context is lost or any error occurs during the buffer swap operation,
     * this method returns `false`.
     *
     * @return `true` if the buffers were successfully swapped, `false` otherwise.
     *
     * @see OnRenderGlContextScope
     */
    fun eglSwapBuffers(): Boolean

    /**
     * Should be called after [OffRenderGlContext] destruction.
     *
     * @see [OffRenderGlContext]
     */
    fun destroy()
}