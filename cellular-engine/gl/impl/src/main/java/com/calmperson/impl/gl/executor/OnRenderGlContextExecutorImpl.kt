package com.calmperson.impl.gl.executor

import com.calmperson.api.gl.executor.OnRenderGlContextExecutor
import com.calmperson.impl.gl.context.OpenGlContextImpl
import kotlinx.coroutines.launch
import java.util.concurrent.CountDownLatch

class OnRenderGlContextExecutorImpl(
    public val name: String
) : OnRenderGlContextExecutor, GlContextExecutorImpl(name) {

    override fun initialize(surface: Any) {
        val initLatch = CountDownLatch(1)
        scope.launch {
            val openGlContext = OpenGlContextImpl()
            openGlContext.initialize()
            openGlContext.setSurface(surface)
            this@OnRenderGlContextExecutorImpl.openGlContext = openGlContext
            initLatch.countDown()
        }
        initLatch.await()
    }
}