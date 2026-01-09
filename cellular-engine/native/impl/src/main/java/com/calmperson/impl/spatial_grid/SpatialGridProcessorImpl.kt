package com.calmperson.impl.spatial_grid

import com.calmperson.api.spatial_grid.SpatialGridProcessor
import com.calmperson.rule.api.Rule
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import java.nio.ByteBuffer
import java.util.concurrent.ExecutorService

class SpatialGridProcessorImpl : SpatialGridProcessor {

    companion object {
        init {
            System.loadLibrary("native_impl")
        }
    }

    override val handle: Long
    override val scope: CoroutineScope

    private val dispatcher: CoroutineDispatcher
    private val executor: ExecutorService
    private val job: Job

    constructor(
        scope: CoroutineScope,
        dispatcher: CoroutineDispatcher,
        executor: ExecutorService,
        job: Job
    ) {
        this.scope = scope
        this.dispatcher = dispatcher
        this.executor = executor
        this.job = job

        this.handle = create()
    }


    override fun process(readBufferHandle: Long, writeBufferHandle: Long, cellStateCount: ByteBuffer, rule: Rule) {
       process(handle, readBufferHandle, writeBufferHandle, cellStateCount, rule.fragmentShader)
    }

    override fun destroy() {
        destroy(handle)
        runBlocking { job.cancelAndJoin() }
        executor.shutdown()
    }

    private external fun process(handle: Long, readBufferHandle: Long, writeBufferHandle: Long, cellStateCount: ByteBuffer, fragmentShader: String)
    private external fun create(): Long
    private external fun destroy(handle: Long)
}