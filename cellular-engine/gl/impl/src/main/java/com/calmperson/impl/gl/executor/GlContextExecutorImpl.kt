package com.calmperson.impl.gl.executor

import com.calmperson.api.gl.executor.GlContextExecutor
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors


public abstract class GlContextExecutorImpl(
    private val name: String
) : GlContextExecutor {

    protected val executor: ExecutorService = Executors.newSingleThreadExecutor { Thread(it, name) }
    public override val dispatcher: CoroutineDispatcher = executor.asCoroutineDispatcher()
    protected val job: Job = SupervisorJob()
    protected val scope: CoroutineScope = CoroutineScope(dispatcher + job)

    protected var isContextInitialized: Boolean = false

    override fun run(block: suspend GlContextExecutor.() -> Unit): Job {
        assertInitialized()

        return scope.launch {
            block.invoke(this@GlContextExecutorImpl)
        }
    }

    override fun runBlocking(block: suspend GlContextExecutor.() -> Unit) {
        assertInitialized()

        val latch = CountDownLatch(1)
        scope.launch {
            block.invoke(this@GlContextExecutorImpl)
            latch.countDown()
        }
        latch.await()
    }

    override fun <T> runBlockingResult(block: suspend GlContextExecutor.() -> T): T {
        assertInitialized()

        val latch = CountDownLatch(1)
        var res: T? = null
        scope.launch {
            res = block.invoke(this@GlContextExecutorImpl)
            latch.countDown()
        }
        latch.await()
        return res!!
    }

    private fun assertInitialized() {
        if (!isContextInitialized) {
            throw IllegalStateException("$name has not been initialized.")
        }
    }


}