package com.calmperson.cellularengine.domain.triplebuffer

import java.util.concurrent.atomic.AtomicBoolean

public abstract class ThreadSafeTripleBuffer<T, E> {

    protected abstract var active: T
    protected abstract var pending: T
    public abstract val modifier: E

    protected val hasChanged: AtomicBoolean = AtomicBoolean(false)

    public abstract fun swap()
    public abstract fun update()

    public fun getActiveBuffer(): T {
        return active
    }

    public fun getPendingBuffer(): T {
        return pending
    }

}