package com.calmperson.api.gl.coroutine_scope

import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue

interface GlContextScope {

    companion object {
        const val CONTINUE = 0L
        const val INTERRUPT = -1L
    }

    val deferredDeletionQueue: DeferredDeletionQueue

    fun startMainLoop(block: () -> Long)
    suspend fun stopMainLoop()
    suspend fun <T> execute(block: () -> T): T
    fun isMainLoopActive(): Boolean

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