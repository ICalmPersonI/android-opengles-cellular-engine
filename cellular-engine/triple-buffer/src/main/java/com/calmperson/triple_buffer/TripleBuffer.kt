package com.calmperson.triple_buffer

public interface TripleBuffer<out T> {
    public fun swap()
    public fun update()
    public fun getActiveBuffer(): T
    public fun dispose()
}