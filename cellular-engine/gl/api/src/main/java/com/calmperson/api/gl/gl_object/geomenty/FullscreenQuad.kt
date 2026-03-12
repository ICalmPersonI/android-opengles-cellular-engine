package com.calmperson.api.gl.gl_object.geomenty

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.Bindable

/**
 * ```
 * VERTICES[] = {
 *    -1, -1, // v0: bottom-left
 *     1, -1, // v1: bottom-right
 *     1,  1, // v2: top-right
 *    -1,  1  // v3: top-left
 * }
 * ```
 */
interface FullscreenQuad : Bindable {
    /**
     * Draws the quad.
     *
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [FullscreenQuad] is bound before invoking this method.
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun draw()

    /**
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun destroy()
}