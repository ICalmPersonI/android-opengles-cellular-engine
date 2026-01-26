package com.calmperson.triple_buffer

import java.util.concurrent.atomic.AtomicBoolean

public abstract class ThreadSafeTripleBuffer<out T, E : T> : TripleBuffer<T> {

    protected abstract var active: E
    protected abstract var pending: E
    public abstract val back: E

    protected val hasChanged: AtomicBoolean = AtomicBoolean(false)

    public fun getCurrentReadBuffer(): E {
        return if (hasChanged.get()) pending else active
    }

    public override fun swap() {
        if (!hasChanged.get()) return
        val temp = active
        active = pending
        pending = temp

        hasChanged.set(false)
    }

    public override fun getActiveBuffer(): T {
        return active
    }

}