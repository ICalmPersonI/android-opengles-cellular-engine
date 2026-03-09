package com.calmperson.api.gl.gl_object.fence


interface Fence {
    fun isComplete(timeout: Long = 0L): Boolean
    fun destroy()
}