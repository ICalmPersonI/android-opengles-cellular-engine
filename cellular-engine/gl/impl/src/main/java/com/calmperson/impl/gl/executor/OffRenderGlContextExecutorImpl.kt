package com.calmperson.impl.gl.executor

import com.calmperson.api.gl.context.OffRenderGlContext
import com.calmperson.api.gl.context.OnRenderGlContext
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.impl.gl.context.OffRenderGlContextImpl
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import java.util.concurrent.CountDownLatch

class OffRenderGlContextExecutorImpl(
    public val name: String,
) : OffRenderGlContextExecutor, GlContextExecutorImpl(name) {

    private lateinit var glContext: OffRenderGlContext

    override fun initialize(onRenderGlContext: OnRenderGlContext) {
        val initLatch = CountDownLatch(1)
        scope.launch {
            glContext = OffRenderGlContextImpl()
            glContext.initialize(onRenderGlContext)
            glContext.makeContextCurrent()
            initLatch.countDown()
        }
        initLatch.await()
        isContextInitialized = true
    }

    override fun destroy() {
        runBlocking { job.cancelAndJoin() }
        executor.shutdown()
        glContext.destroy()
    }

}