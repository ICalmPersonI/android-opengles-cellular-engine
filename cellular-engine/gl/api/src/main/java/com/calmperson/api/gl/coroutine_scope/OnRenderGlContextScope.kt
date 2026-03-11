package com.calmperson.api.gl.coroutine_scope

import kotlinx.coroutines.CoroutineScope
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext

/**
 * Coroutine scope for [OnRenderGlContext].
 * Created using a single-thread executor `(Executors.newSingleThreadExecutor)`.
 *
 * @see [OnRenderGlContext]
 */
interface OnRenderGlContextScope : CoroutineScope {
    fun release()
}