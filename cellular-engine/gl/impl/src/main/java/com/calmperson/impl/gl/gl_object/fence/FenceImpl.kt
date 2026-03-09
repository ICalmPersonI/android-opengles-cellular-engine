package com.calmperson.impl.gl.gl_object.fence

import com.calmperson.api.gl.gl_object.fence.Fence
import com.calmperson.impl.gl.NativeObject

internal class FenceImpl : NativeObject, Fence {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    constructor() {
        super.initialize(create())
    }

    override fun isComplete(timeout: Long): Boolean {
        return isComplete(getHandle(), timeout)
    }

    override fun destroy() {
        onDestroy { handle ->
            destroy(handle)
        }
    }

    private external fun create(): Long
    private external fun isComplete(handle: Long, timeout: Long): Boolean
    private external fun destroy(handle: Long)
}