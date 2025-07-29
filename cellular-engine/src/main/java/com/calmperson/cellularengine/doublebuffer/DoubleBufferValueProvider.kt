package com.calmperson.cellularengine.doublebuffer

public interface DoubleBufferValueProvider<out T> {
    public fun getActive(): T
}