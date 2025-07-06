package com.calmperson.cellularengine.doublebuffer

import com.calmperson.cellularengine.celldataholder.CellData
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap

abstract class DoubleBuffer<T>() : DoubleBufferValueProvider<T> {

    protected abstract var _current: T
    protected abstract var _next: T

    abstract fun update(hashes: LongArray)
    abstract fun update(cells: Long2ObjectOpenHashMap<CellData?>)

    override fun getCurrent(): T  = _current

    protected fun swap() {
        val temp = _current
        _current = _next
        _next = temp
    }
}