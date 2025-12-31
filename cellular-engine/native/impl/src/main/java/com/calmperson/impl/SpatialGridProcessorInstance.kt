package com.calmperson.impl

import com.calmperson.api.spatialgrid.SpatialGridProcessor
import com.calmperson.rule.api.Rule
import java.nio.ByteBuffer

class SpatialGridProcessorInstance : SpatialGridProcessor {

    companion object {
        init {
            System.loadLibrary("native_impl")
        }
    }

    override val handle: Long

    constructor() {
        this.handle = create()
    }


    override fun process(readBufferHandle: Long, writeBufferHandle: Long, cellStateCount: ByteBuffer, rule: Rule) {
       process(handle, readBufferHandle, writeBufferHandle, cellStateCount, rule.fragmentShader)
    }

    override fun destroy() {
        destroy(handle)
    }

    private external fun process(handle: Long, readBufferHandle: Long, writeBufferHandle: Long, cellStateCount: ByteBuffer, fragmentShader: String)
    private external fun create(): Long
    private external fun destroy(handle: Long)
}