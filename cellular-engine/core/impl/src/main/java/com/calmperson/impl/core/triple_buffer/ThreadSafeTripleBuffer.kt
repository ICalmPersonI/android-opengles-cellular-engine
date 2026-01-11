package com.calmperson.impl.core.triple_buffer

import com.calmperson.api.core.TripleBuffer
import java.util.concurrent.atomic.AtomicBoolean

public abstract class ThreadSafeTripleBuffer<T, E : T> : TripleBuffer<T> {

    protected abstract var active: E
    protected abstract var pending: E
    public abstract val back: E

    protected val hasChanged: AtomicBoolean = AtomicBoolean(false)

    public override fun swap() {
        if (!hasChanged.get()) return
        val temp = active
        active = pending
        pending = temp

        hasChanged.set(false)
    }

    public override fun getActiveBuffer(): T {
        return active
    }

}