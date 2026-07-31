package com.calmperson.api.gl.gl_object

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope

/**
 * Contract for lazy initialization of GL objects.
 * Implementations create the underlying GL object on the first [bind] call.
 */
interface Bindable : GlObject {

    /**
     * Performs lazy initialization and binds the GL object.
     *
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun bind()
}