package com.calmperson.api

interface NativeObject {
    val handle: Long
    fun destroy()
}