package com.calmperson.triple_buffer

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicBoolean

abstract class ThreadSafeTripleBuffer<T, E : T> : TripleBuffer<T> {

    protected abstract var active: E
    protected abstract var pending: E
    abstract val back: E

    protected val hasChanged: AtomicBoolean = AtomicBoolean(false)
    protected val mutex = Mutex()

    fun getCurrentReadBuffer(): T {
        return if (hasChanged.get()) pending else active
    }

    override suspend fun swap() {
        if (!hasChanged.get()) return
        mutex.withLock {
            val temp = active
            active = pending
            pending = temp

            hasChanged.set(false)
        }
    }

    override fun getActiveBuffer(): T {
        return active
    }

}