package com.calmperson.cellularengine.domain.triplebuffer

import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

public abstract class TripleBuffer<T, E : T> : TripleBufferActiveBufferValueProvider<T> {

    protected abstract val _active: AtomicReference<T>
    protected abstract var pending: T
    public abstract val modifier: E

    protected val hasChanged: AtomicBoolean = AtomicBoolean(false)

    public fun swap() {
        if (!hasChanged.get()) return
        val temp = _active.get()
        _active.set(pending)
        pending = temp

        hasChanged.set(false)
    }

    public abstract fun update()

    public fun getActive(): T {
        return _active.get()
    }
}