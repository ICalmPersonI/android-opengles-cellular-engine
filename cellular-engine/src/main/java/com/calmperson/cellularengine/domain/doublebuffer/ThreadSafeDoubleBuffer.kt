package com.calmperson.cellularengine.domain.doublebuffer

import java.util.concurrent.atomic.AtomicBoolean

public abstract class ThreadSafeDoubleBuffer<T, E : T> {

    protected abstract var active: E
    protected abstract var pending: E

    protected val hasChanged: AtomicBoolean = AtomicBoolean(false)
    protected val hasRead: AtomicBoolean = AtomicBoolean(false)

    public abstract fun swap()
    public abstract fun update()

    public fun isReadyToUpdate(): Boolean {
        return hasRead.get()
    }

    public fun getActiveBuffer(): T {
        return active
    }

    public fun getPendingBuffer(): E {
        return pending
    }

}