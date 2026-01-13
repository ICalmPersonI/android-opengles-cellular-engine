package com.calmperson.api.core

public interface TripleBuffer<out T> {
    public fun swap()
    public fun update()
    public fun getActiveBuffer(): T
}