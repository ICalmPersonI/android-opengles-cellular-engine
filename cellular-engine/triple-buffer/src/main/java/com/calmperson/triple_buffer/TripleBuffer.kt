package com.calmperson.triple_buffer

public interface TripleBuffer<out T> {
    public suspend fun swap()
    public suspend fun update()
    public fun getActiveBuffer(): T
    public fun dispose()
}