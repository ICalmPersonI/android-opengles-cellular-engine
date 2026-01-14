package com.calmperson.impl.gl.fence

import com.calmperson.api.gl.fence.Fence

class FenceImpl : Fence {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override val handle: Long

    public constructor() {
        this.handle = create()
    }

    override fun isComplete(timeout: Long): Boolean {
        return isComplete(handle, timeout)
    }

    override fun destroy() {
        destroy(handle)
    }

    private external fun create(): Long
    private external fun isComplete(handle: Long, timeout: Long): Boolean
    private external fun destroy(handle: Long)
}