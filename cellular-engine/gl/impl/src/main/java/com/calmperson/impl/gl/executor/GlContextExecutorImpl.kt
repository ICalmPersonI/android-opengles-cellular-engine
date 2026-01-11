package com.calmperson.impl.gl.executor

import com.calmperson.api.gl.context.OpenGlContext
import com.calmperson.api.gl.executor.GlContextExecutor
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors


public abstract class GlContextExecutorImpl(
    private val name: String
) : GlContextExecutor {

    private val executor: ExecutorService = Executors.newSingleThreadExecutor { Thread(it, name) }
    public override val dispatcher: CoroutineDispatcher = executor.asCoroutineDispatcher()
    private val job: Job = SupervisorJob()
    protected val scope: CoroutineScope = CoroutineScope(dispatcher + job)

    protected lateinit var openGlContext: OpenGlContext

    override fun invoke(block: suspend (GlContextExecutor) -> Unit): Job {
        return scope.launch {
            block.invoke(this@GlContextExecutorImpl)
        }
    }

    override suspend fun eglSwapBuffers() = withContext(dispatcher) {
        openGlContext.eglSwapBuffers()
    }

    override fun destroy() {
        openGlContext.destroy()
        runBlocking { job.cancelAndJoin() }
        executor.shutdown()
    }
}