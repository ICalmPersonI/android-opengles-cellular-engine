package com.calmperson.api.gl.gl_object.geomenty

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.Bindable


/**
 * Represents a rectangular frame.
 *
 * ```
 * VERTICES[] = {
 *     0, 0, 0,  // outer BL
 *     1, 0, 0,  // outer BR
 *     1, 1, 0,  // outer TR
 *     0, 1, 0,  // outer TL
 *
 *     0, 0, 1,  // inner BL
 *     1, 0, 1,  // inner BR
 *     1, 1, 1,  // inner TR
 *     0, 1, 1,  // inner TL
 * };
 * ```
 */
interface RectFrame : Bindable {
    /**
     * Draws the frame.
     *
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     * Ensure that the [RectFrame] is bound before invoking this method.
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