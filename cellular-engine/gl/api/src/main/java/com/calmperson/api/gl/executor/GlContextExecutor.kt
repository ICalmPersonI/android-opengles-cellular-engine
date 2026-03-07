package com.calmperson.api.gl.executor

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job

interface GlContextExecutor {
    val dispatcher: CoroutineDispatcher

    fun run(block: suspend GlContextExecutor.() -> Unit): Job
    fun runBlocking(block: suspend GlContextExecutor.() -> Unit)

    suspend fun release()
}