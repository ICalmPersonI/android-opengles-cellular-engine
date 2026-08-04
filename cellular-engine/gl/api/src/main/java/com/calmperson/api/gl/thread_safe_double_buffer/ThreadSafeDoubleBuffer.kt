package com.calmperson.api.gl.thread_safe_double_buffer

import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * The [front] buffer is intended to be read-only.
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

    private val lock = ReentrantLock()

    private var backBufferLocked = false
    private var backBufferChanged = false

    override fun getFrontBuffer(): T = lock.withLock { return@withLock front }

    /**
     * This method is protected by [ReentrantLock].
     *
     * @see [unlockBackBuffer]
     * @see [getBackBuffer]
     * @see [swap]
     */
    fun lockBackBuffer() = lock.withLock {
        backBufferLocked = true
    }

    /**
     * Unlocks the back buffer and marks it as changed.
     *
     * This method is protected by [ReentrantLock].
     *
     * @see [lockBackBuffer]
     * @see [getBackBuffer]
     * @see [swap]
     */
    fun unlockBackBuffer() = lock.withLock {
        backBufferLocked = false
        backBufferChanged = true
    }

    /**
     * This method is protected by [ReentrantLock].
     *
     * @see [lockBackBuffer]
     * @see [unlockBackBuffer]
     * @see [swap]
     */
    fun getBackBuffer(): E = lock.withLock { return@withLock back }

    /**
     * Swap the [front] and [back] buffers.
     *
     * This method is protected by [ReentrantLock].
     *
     * @see [lockBackBuffer]
     */
    override fun swap() = lock.withLock {
        if (backBufferLocked || !backBufferChanged) return@withLock

        val temp = front
        front = back
        back = temp

        backBufferChanged = false
    }

}