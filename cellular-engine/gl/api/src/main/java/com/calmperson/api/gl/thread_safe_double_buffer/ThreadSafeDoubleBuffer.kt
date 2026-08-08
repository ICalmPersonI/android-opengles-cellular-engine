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
 * @see [unlockBackBuffer]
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
     */
    fun lockBackBuffer() = lock.withLock {
        backBufferLocked = true
    }

    /**
     * Unlocks the back buffer and marks it as changed.
     *
     * This method is protected by [ReentrantLock].
     */
    fun unlockBackBuffer() = lock.withLock {
        backBufferLocked = false
        backBufferChanged = true
    }

    /**
     * This method is protected by [ReentrantLock].
     */
    fun getBackBuffer(): E = lock.withLock { return@withLock back }

    /**
     * Swaps the [front] and [back] buffers only if the back buffer isn't locked and has been changed.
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