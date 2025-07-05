package com.calmperson.cellularengine.doublebuffer

abstract class DoubleBuffer<T>() : DoubleBufferValueProvider<T> {

    protected abstract var _current: T
    protected abstract var _next: T

    abstract fun update(hashes: LongArray)

    override fun getCurrent(): T  = _current

    protected fun swap() {
        val temp = _current
        _current = _next
        _next = temp
    }
}