package com.calmperson.api.gl.thread_safe_triple_buffer

import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock


/**
 * The [front] buffer is intended to be read-only.
 *
 * @see [getFrontBuffer]
 * @see [getBackBuffer]
 * @see [swap]
 * @see [updatePendingBuffer]
 */
abstract class ThreadSafeTripleBuffer<T, E : T>(
    private var front: E,
    private var pending: E,
    private var back: E
): ThreadSafeTripleBufferView<T> {

    private var pendingBufferHasChanged = false

    private val lock = ReentrantLock()

    /**
     * This method is protected by [ReentrantLock].
     */
    override fun getFrontBuffer(): T = lock.withLock { return@withLock front }

    /**
     * Swaps the [back] and [pending] buffers only if the pending buffer has been changed.
     *
     * This method is protected by [ReentrantLock].
     */
    override fun swap() = lock.withLock {
        if (!pendingBufferHasChanged) return@withLock

        val temp = front
        front = pending
        pending = temp

        pendingBufferHasChanged = false
    }

    /**
     * This method is protected by [ReentrantLock].
     */
    fun getBackBuffer(): E = lock.withLock { return@withLock back }

    /**
     * Swaps the [back] and [pending] buffers and marks the [pending] buffer as changed.
     *
     * This method is protected by [ReentrantLock].
     */
    fun updatePendingBuffer() = lock.withLock {
        val temp = pending
        pending = back
        back = temp

        pendingBufferHasChanged = true
    }

}