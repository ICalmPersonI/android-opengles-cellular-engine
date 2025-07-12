package com.calmperson.cellularengine.doublebuffer

import com.calmperson.cellularengine.contoller.PendingCell
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import java.util.concurrent.atomic.AtomicReference

abstract class DoubleBuffer<T>() : DoubleBufferValueProvider<T> {

    protected abstract val _current: AtomicReference<T>
    protected abstract var _next: T

    abstract fun update(hashes: LongArray)
    abstract fun update(hashes: LongArray, additional: ObjectArrayList<PendingCell>)

    override fun getCurrent(): T  = _current.get()

    protected fun swap() {
        val temp = _current.get()
        _current.set(_next)
        _next = temp
    }
}