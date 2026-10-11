package com.calmperson.impl.gl.coroutine_scope

import com.calmperson.api.gl.coroutine_scope.GlContextScope
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import java.util.concurrent.ExecutorService
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.CoroutineContext

internal abstract class GlContextScopeImpl(
    private val executor: ExecutorService,
    private val mainLoopBaseDelayMs: Long,
    override val deferredDeletionQueue: DeferredDeletionQueue
) : GlContextScope {
    private val job = SupervisorJob()
    private val coroutineContext: CoroutineContext = executor.asCoroutineDispatcher() + job

    private var mainLoopJob: Job? = null

    private var mainLoopDelayMs = AtomicLong(mainLoopBaseDelayMs)

    override fun startMainLoop(block: () -> GlContextScope.MainLoopStatus) {
        mainLoopJob = CoroutineScope(coroutineContext).launch {
            while (isActive) {
                val status = block.invoke()

                deferredDeletionQueue.flush()
                when (status) {
                    GlContextScope.MainLoopStatus.Ok -> { delay(mainLoopDelayMs.get()) }
                    GlContextScope.MainLoopStatus.SkipDelay -> { }
                    GlContextScope.MainLoopStatus.Interrupt -> break
                }

                yield()
            }
        }
    }

    override suspend fun stopMainLoop() {
        mainLoopJob?.cancelAndJoin()
    }

    override suspend fun <T> execute(block: () -> T): T = withContext(coroutineContext) {
        block.invoke()
    }

    override fun isMainLoopActive(): Boolean = mainLoopJob?.isActive ?: false

    override fun scaleMainLoopDelayMs(factor: Float) {
        mainLoopDelayMs.set((mainLoopBaseDelayMs * factor).toLong())
    }

    override fun shutdown() {
        mainLoopJob?.cancel()
        job.cancel()
        executor.shutdown()
    }

}