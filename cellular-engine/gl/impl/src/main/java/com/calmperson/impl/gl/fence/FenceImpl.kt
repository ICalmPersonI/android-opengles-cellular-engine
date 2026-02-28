package com.calmperson.impl.gl.fence

import com.calmperson.api.gl.fence.Fence
import com.calmperson.impl.gl.NativeObjectImpl

internal class FenceImpl : NativeObjectImpl, Fence {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    constructor() {
        this.handle = create()
        assertCreation()
    }

    override suspend fun bind() {
        assertUseAfterFree()
    }

    override suspend fun isComplete(timeout: Long): Boolean {
        assertUseAfterFree()
        return isComplete(handle, timeout)
    }

    override fun destroy() {
        assertUseAfterFree()
        destroy(handle)
        handle = 0L
    }

    private external fun create(): Long
    private external fun isComplete(handle: Long, timeout: Long): Boolean
    private external fun destroy(handle: Long)
}