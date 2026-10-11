package com.calmperson.api.gl.coroutine_scope

import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue

interface GlContextScope {

    sealed interface MainLoopStatus {
        object Ok : MainLoopStatus
        object SkipDelay : MainLoopStatus
        object Interrupt : MainLoopStatus
    }

    val deferredDeletionQueue: DeferredDeletionQueue

    fun startMainLoop(block: () -> MainLoopStatus)
    suspend fun stopMainLoop()
    suspend fun <T> execute(block: () -> T): T
    fun isMainLoopActive(): Boolean
    fun scaleMainLoopDelayMs(factor: Float)

    /**
     * Shutdown this GL context.
     *
     * This scope owns the deferredDeletionQueue, which is processed by the main
     * loop of this GlContextScope. The queue must be flushed before shutdown by
     * executing the flush operation inside this context:
     *```
     * execute {
     *     deferredDeletionQueue.flush()
     * }
     * ```
     */
    fun shutdown()
}