package com.calmperson.api.gl.executor

import com.calmperson.api.gl.texture.Texture
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job

interface GlContextExecutor {
    val dispatcher: CoroutineDispatcher

    fun run(block: suspend () -> Unit): Job
    fun runBlocking(block: suspend () -> Unit)
    fun <T> runBlockingResult(block: suspend () -> T): T
    fun destroy()

}