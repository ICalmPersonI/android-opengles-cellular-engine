package com.calmperson.api.gl

interface NativeObject {
    val handle: Long
    fun destroy()
}