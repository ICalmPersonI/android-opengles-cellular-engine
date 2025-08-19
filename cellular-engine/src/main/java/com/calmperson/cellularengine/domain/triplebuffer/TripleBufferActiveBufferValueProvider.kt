package com.calmperson.cellularengine.domain.triplebuffer


public interface TripleBufferActiveBufferValueProvider<T> {
    public fun getActiveBuffer(): T
}