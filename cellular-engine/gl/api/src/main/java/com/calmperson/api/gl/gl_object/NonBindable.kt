package com.calmperson.api.gl.gl_object

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope

/**
 * Objects implementing [NonBindable] are wrappers without lazy initialization.
 * They must be created strictly within [OffRenderGlContextScope] or
 * [OnRenderGlContextScope].
 *
 * @see OnRenderGlContextScope
 * @see OffRenderGlContextScope
 */
interface NonBindable : GlObject