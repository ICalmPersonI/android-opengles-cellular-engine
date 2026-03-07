package com.calmperson.triple_buffer

interface TripleBuffer<out T> {
    suspend fun swap()
    suspend fun update()
    fun getActiveBuffer(): T
    suspend fun release()
}