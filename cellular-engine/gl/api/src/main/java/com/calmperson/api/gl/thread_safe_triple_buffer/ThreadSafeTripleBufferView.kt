package com.calmperson.api.gl.thread_safe_triple_buffer

import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope

/**
 * Contract for [OnRenderGlContextScope] to access the front buffer
 * and attempt to swap it with the pending buffer.
 *
 * For more details see [ThreadSafeTripleBuffer].
 *
 * @see [ThreadSafeTripleBuffer]
 */
interface ThreadSafeTripleBufferView<out T> {
    fun getFrontBuffer(): T
    fun swap()
}
