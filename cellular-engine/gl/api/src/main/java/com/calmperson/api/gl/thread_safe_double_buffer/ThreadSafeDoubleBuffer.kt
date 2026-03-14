package com.calmperson.api.gl.thread_safe_double_buffer

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicBoolean
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope

/**
 * This double buffer is designed only to share data between the
 * [OffRenderGlContextScope] and the [OnRenderGlContextScope].
 *
 * Multithreaded interaction could otherwise lead to undefined or inconsistent behavior.
 *
 * The [front] buffer is intended to be read-only within the [OnRenderGlContextScope].
 *
 * The special methods [lockBackBuffer] and [unlockBackBuffer] are provided
 * to temporarily lock the [back] buffer during modification, preventing [swap]
 * while the [back] buffer is being updated.
 *
 * @see [mutex]
 * @see [lockBackBuffer]
 */
abstract class ThreadSafeDoubleBuffer<T, E : T>(
    private var front: E,
    private var back: E
) : ThreadSafeDoubleBufferView<T> {

    private val backBufferModified: AtomicBoolean = AtomicBoolean(false)
    private val lockBackBuffer: AtomicBoolean = AtomicBoolean(false)

    /**
     * The [mutex] prevents race conditions between [lockBackBuffer], [unlockBackBuffer],
     * [getBackBuffer], and [swap].
     *
     * In practice such race conditions are extremely rare, but without synchronization
     * their absence cannot be formally guaranteed.
     *
     * @see [lockBackBuffer]
     */
    private val mutex = Mutex()

    /**
     * Get the front buffer.
     */
    override fun getFrontBuffer(): T {
        return front
    }

    /**
     * Locks the [back] buffer to prevent [swap] operations until modifications are complete.
     *
     * Typical usage:
     * ```
     * val doubleBuffer = ThreadSafeDoubleBuffer()
     * doubleBuffer.lockBackBuffer()
     * val back = doubleBuffer.getBackBuffer()
     * back.clear()
     * doubleBuffer.unlockBackBuffer()
     * ```
     *
     * This approach ensures that the [back] buffer is always up to date.
     * The render thread periodically attempts to swap the [back] and [front] buffers using [swap].
     *
     * All operations—[lockBackBuffer], [unlockBackBuffer], [getBackBuffer], and [swap]—
     * are protected by [mutex].
     *
     * This method itself is also protected by [mutex].
     */
    suspend fun lockBackBuffer() = mutex.withLock {
        lockBackBuffer.set(true)
    }

    /**
     * Unlocks the back buffer after modification.
     *
     * This method also marks the back buffer as dirty, indicating that
     * its contents have been updated and may need to be swapped with the front buffer.
     *
     * This method is protected by [mutex].
     *
     * @see [lockBackBuffer]
     */
    suspend fun unlockBackBuffer() = mutex.withLock {
        backBufferModified.set(true)
        lockBackBuffer.set(false)
    }

    /**
     * Get the back buffer.
     *
     * This method is protected by [mutex].
     *
     * @see [lockBackBuffer]
     */
    suspend fun getBackBuffer(): E = mutex.withLock {
        return back
    }

    /**
     * Swap the [front] and [back] buffers.
     *
     * This method is protected by [mutex].
     *
     * @see [lockBackBuffer]
     */
    override suspend fun swap() = mutex.withLock {
        if (!backBufferModified.get() || lockBackBuffer.get()) return
        val temp = front
        front = back
        back = temp
        backBufferModified.set(false)
    }

}