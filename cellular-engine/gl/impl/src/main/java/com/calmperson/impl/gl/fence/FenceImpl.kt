package com.calmperson.impl.gl.fence

import com.calmperson.api.gl.fence.Fence

internal class FenceImpl : Fence {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override val handle: Long

    constructor() {
        this.handle = create()
    }

    override suspend fun bind() { }

    override suspend fun isComplete(timeout: Long): Boolean {
        return isComplete(handle, timeout)
    }

    override suspend fun destroy() {
        destroy(handle)
    }

    private external fun create(): Long
    private external fun isComplete(handle: Long, timeout: Long): Boolean
    private external fun destroy(handle: Long)
}