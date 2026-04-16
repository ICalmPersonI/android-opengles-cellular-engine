package com.calmperson.impl.gl.coroutine_score

import com.calmperson.api.gl.coroutine_scope.GlContextScopeFactory
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.coroutines.CoroutineContext

object GlContextScopeFactoryImpl : GlContextScopeFactory {

    override fun createOnRenderGlContextScope(): OnRenderGlContextScope {
        return object : OnRenderGlContextScope {
            private val executor: ExecutorService = Executors.newSingleThreadExecutor { Thread(it, "OnRenderThread") }
            private val job = SupervisorJob()
            override val coroutineContext: CoroutineContext = executor.asCoroutineDispatcher() + job

            override fun release() {
                job.cancel()
                executor.shutdown()
            }
        }
    }

    override fun createOffRenderGlContextScope(): OffRenderGlContextScope {
        return object : OffRenderGlContextScope {
            private val executor: ExecutorService = Executors.newSingleThreadExecutor { Thread(it, "OffRenderThread") }
            private val job = SupervisorJob()
            override val coroutineContext: CoroutineContext = executor.asCoroutineDispatcher() + job

            override fun release() {
                job.cancel()
                executor.shutdown()
            }
        }
    }

}