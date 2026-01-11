package com.calmperson.api.gl.executor

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job

interface GlContextExecutor {
    val dispatcher: CoroutineDispatcher

    fun invoke(block: suspend (GlContextExecutor) -> Unit): Job
    suspend fun eglSwapBuffers()
    fun destroy()

}