package com.calmperson.cellularengine.triplebuffer


public interface TripleBufferActiveBufferValueProvider<out T> {
    public fun getActiveBuffer(): T
}