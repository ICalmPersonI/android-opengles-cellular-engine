package com.calmperson.impl.gl.coroutine_score

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import kotlinx.coroutines.asCoroutineDispatcher
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.coroutines.CoroutineContext

object GlContextScopeFactory {

    fun createOnRenderGlContextScope(): OnRenderGlContextScope {
        return object : OnRenderGlContextScope {
            private val executor: ExecutorService = Executors.newSingleThreadExecutor { Thread(it, "OnRenderThread") }
            override val coroutineContext: CoroutineContext = executor.asCoroutineDispatcher()

            override fun release() {
                executor.shutdown()
            }
        }
    }

    fun createOffRenderGlContextScope(): OffRenderGlContextScope {
        return object : OffRenderGlContextScope {
            private val executor: ExecutorService = Executors.newSingleThreadExecutor { Thread(it, "OffRenderThread") }
            override val coroutineContext: CoroutineContext = executor.asCoroutineDispatcher()

            override fun release() {
                executor.shutdown()
            }
        }
    }

}