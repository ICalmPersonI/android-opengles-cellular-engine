package com.calmperson.api.gl.fence

import com.calmperson.api.gl.NativeObject

interface Fence : NativeObject {
    fun isComplete(timeout: Long = 0L): Boolean
}