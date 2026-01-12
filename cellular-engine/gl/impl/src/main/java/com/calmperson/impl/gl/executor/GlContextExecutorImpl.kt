package com.calmperson.impl.gl.executor

import com.calmperson.api.gl.executor.GlContextExecutor
import com.calmperson.api.gl.texture.Texture
import com.calmperson.impl.gl.texture.TextureImpl
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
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

    override fun run(block: suspend () -> Unit): Job {
        return scope.launch {
            block.invoke()
        }
    }

    override fun runBlocking(block: suspend () -> Unit) {
        val latch = CountDownLatch(1)
        scope.launch {
            block.invoke()
            latch.countDown()
        }
        latch.await()
    }

    override fun <T> runBlockingResult(block: suspend () -> T): T {
        val latch = CountDownLatch(1)
        var res: T? = null
        scope.launch {
            res = block.invoke()
            latch.countDown()
        }
        latch.await()
        return res!!
    }

}