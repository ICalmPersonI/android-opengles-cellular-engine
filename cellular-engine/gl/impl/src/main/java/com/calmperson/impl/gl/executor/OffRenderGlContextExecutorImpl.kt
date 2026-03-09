package com.calmperson.impl.gl.executor

import android.util.Log
import com.calmperson.api.gl.gl_object.context.OffRenderGlContext
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.impl.gl.gl_object.context.OffRenderGlContextImpl
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import java.util.concurrent.CountDownLatch

class OffRenderGlContextExecutorImpl(
    val name: String,
) : OffRenderGlContextExecutor, GlContextExecutorImpl(name) {

    private lateinit var glContext: OffRenderGlContext

    override fun initialize(onRenderGlContext: OnRenderGlContext) {
        if (isContextInitialized) {
            throw IllegalStateException("${this::class.simpleName} is already initialized.")
        }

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

    override suspend fun release() {
        assertInitialized()

        job.cancelAndJoin()
        executor.shutdown()
        glContext.destroy()

        Log.i(this::class.simpleName, "Has been released.")
    }

}