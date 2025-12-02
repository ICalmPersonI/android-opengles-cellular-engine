package com.calmperson.api

public interface TripleBuffer<out T> {
    public fun swap()
    public fun update()
    public fun getActiveBuffer(): T
}