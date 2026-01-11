package com.calmperson.impl.gl.executor

import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.impl.gl.context.OpenGlContextImpl
import kotlinx.coroutines.launch
import java.util.concurrent.CountDownLatch

class OffRenderGlContextExecutorImpl(
    public val name: String
) : OffRenderGlContextExecutor, GlContextExecutorImpl(name) {

    override fun initialize() {
        val initLatch = CountDownLatch(1)
        scope.launch {
            val openGlContext = OpenGlContextImpl()
            openGlContext.initializeAsOffRender()
            this@OffRenderGlContextExecutorImpl.openGlContext = openGlContext
            initLatch.countDown()
        }
        initLatch.await()
    }

}