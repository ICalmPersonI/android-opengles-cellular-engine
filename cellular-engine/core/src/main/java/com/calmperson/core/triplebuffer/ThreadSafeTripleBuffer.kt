package com.calmperson.core.triplebuffer

import java.util.concurrent.atomic.AtomicBoolean

public abstract class ThreadSafeTripleBuffer<T, E : T> {

    protected abstract var active: E
    protected abstract var pending: E
    public abstract val back: E

    protected val hasChanged: AtomicBoolean = AtomicBoolean(false)

    public fun swap() {
        if (!hasChanged.get()) return
        val temp = active
        active = pending
        pending = temp

        hasChanged.set(false)
    }

    public abstract fun update()

    public fun getActiveBuffer(): T {
        return active
    }

}