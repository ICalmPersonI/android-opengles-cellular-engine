package com.calmperson.cellularfield.doublebuffer

interface DoubleBufferValueProvider<out T> {
    fun getCurrent(): T
}