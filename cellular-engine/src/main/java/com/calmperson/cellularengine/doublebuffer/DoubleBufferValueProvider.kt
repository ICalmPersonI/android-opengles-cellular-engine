package com.calmperson.cellularengine.doublebuffer

interface DoubleBufferValueProvider<out T> {
    fun getCurrent(): T
}