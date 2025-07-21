package com.calmperson.cellularengine.doublebuffer

import com.calmperson.cellularengine.contoller.PendingCell
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import java.util.concurrent.atomic.AtomicReference

public abstract class DoubleBuffer<T> : DoubleBufferValueProvider<T> {

    protected abstract val current: AtomicReference<T>
    protected abstract var next: T

    public abstract fun update(t: T)
    public abstract fun update(t: T, additional: ObjectArrayList<PendingCell>)

    protected fun swap() {
        val temp = current.get()
        current.set(next)
        next = temp
    }
}