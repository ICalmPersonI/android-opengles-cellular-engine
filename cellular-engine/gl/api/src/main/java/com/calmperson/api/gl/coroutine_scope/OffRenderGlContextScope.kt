package com.calmperson.api.gl.coroutine_scope

import com.calmperson.api.gl.gl_object.context.OffRenderGlContext

/**
 * Coroutine scope for [OffRenderGlContext].
 * Created using a single-thread executor `(Executors.newSingleThreadExecutor)`.
 *
 * @see [OffRenderGlContext]
 */
interface OffRenderGlContextScope : GlContextScope