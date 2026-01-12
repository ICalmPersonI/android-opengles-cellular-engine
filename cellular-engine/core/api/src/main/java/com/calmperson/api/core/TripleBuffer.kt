package com.calmperson.api.core

public interface TripleBuffer<out T> {
    public fun swap()
    public suspend fun _update()
    public fun update()
    public fun getActiveBuffer(): T
}