package com.calmperson.api.gl.thread_safe_double_buffer

import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope

/**
 * Contract for [OnRenderGlContextScope] to access the front buffer
 * and attempt to swap it with the back buffer.
 *
 * For more details see [ThreadSafeDoubleBuffer].
 *
 * @see [ThreadSafeDoubleBuffer]
 */
interface ThreadSafeDoubleBufferView<out T> {
    suspend fun swap()
    fun getFrontBuffer(): T
    fun release()
}