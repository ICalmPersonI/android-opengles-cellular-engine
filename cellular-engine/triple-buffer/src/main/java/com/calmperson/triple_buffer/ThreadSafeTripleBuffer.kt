package com.calmperson.triple_buffer

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicBoolean

public abstract class ThreadSafeTripleBuffer<T, E : T> : TripleBuffer<T> {

    protected abstract var active: E
    protected abstract var pending: E
    public abstract val back: E

    protected val hasChanged: AtomicBoolean = AtomicBoolean(false)
    protected val mutex = Mutex()

    public fun getCurrentReadBuffer(): T {
        return if (hasChanged.get()) pending else active
    }

    public override suspend fun swap() {
        if (!hasChanged.get()) return
        mutex.withLock {
            val temp = active
            active = pending
            pending = temp

            hasChanged.set(false)
        }
    }

    public override fun getActiveBuffer(): T {
        return active
    }

}