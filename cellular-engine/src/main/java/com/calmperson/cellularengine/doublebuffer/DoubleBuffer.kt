package com.calmperson.cellularengine.doublebuffer

import java.util.concurrent.atomic.AtomicReference

public abstract class DoubleBuffer<T> : DoubleBufferValueProvider<T> {

    protected abstract val _active: AtomicReference<T>
    protected abstract var next: T

    public fun swap() {
        val temp = _active.get()
        _active.set(next)
        next = temp
    }

    public fun getPendingBuffer(): T {
        return next
    }
}