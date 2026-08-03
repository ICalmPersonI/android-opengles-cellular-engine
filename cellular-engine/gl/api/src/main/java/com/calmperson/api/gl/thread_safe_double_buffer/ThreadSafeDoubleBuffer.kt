package com.calmperson.api.gl.thread_safe_double_buffer

import java.util.concurrent.atomic.AtomicBoolean
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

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
 * @see [ReentrantLock]
 * @see [lockBackBuffer]
 */
abstract class ThreadSafeDoubleBuffer<T, E : T>(
    private var front: E,
    private var back: E
) : ThreadSafeDoubleBufferView<T> {

    private val backBufferModified: AtomicBoolean = AtomicBoolean(false)
    private val lockBackBuffer: AtomicBoolean = AtomicBoolean(false)

    private val lock = ReentrantLock()

    override fun getFrontBuffer(): T {
        return front
    }

    /**
     * This method is protected by [ReentrantLock].
     *
     * @see [unlockBackBuffer]
     * @see [getBackBuffer]
     * @see [swap]
     */
    fun lockBackBuffer() = lock.withLock {
        lockBackBuffer.set(true)
    }

    /**
     * This method is protected by [ReentrantLock].
     *
     * @see [lockBackBuffer]
     * @see [getBackBuffer]
     * @see [swap]
     */
    fun unlockBackBuffer() = lock.withLock {
        backBufferModified.set(true)
        lockBackBuffer.set(false)
    }

    /**
     * Get the back buffer.
     *
     * This method is protected by [ReentrantLock].
     *
     * @see [lockBackBuffer]
     * @see [unlockBackBuffer]
     * @see [swap]
     */
    fun getBackBuffer(): E = lock.withLock {
        return back
    }

    /**
     * Swap the [front] and [back] buffers.
     *
     * This method is protected by [ReentrantLock].
     *
     * @see [lockBackBuffer]
     */
    override fun swap() = lock.withLock {
        if (!backBufferModified.get() || lockBackBuffer.get()) return
        val temp = front
        front = back
        back = temp
        backBufferModified.set(false)
    }

}