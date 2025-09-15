package com.calmperson.cellularengine.domain.triplebuffer

import java.util.concurrent.atomic.AtomicBoolean

public abstract class ThreadSafeTripleBuffer<T : Immutable, E : Mutable> {

    protected abstract var active: T
    protected abstract var pending: T
    public abstract val back: E

    protected val hasChanged: AtomicBoolean = AtomicBoolean(false)

    public fun swap() {
        if (!hasChanged.get()) return
        val temp = active
        active = pending
        pending = temp

        hasChanged.set(false)
    }

    public fun update() {
        pending.copyFrom(back)
        hasChanged.set(true)
    }

    public fun getActiveBuffer(): T {
        return active
    }

    public fun getCurrentReadBuffer(): T {
        return if (hasChanged.get()) pending else active
    }

}