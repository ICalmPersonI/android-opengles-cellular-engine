package com.calmperson.impl.gl.executor

import android.util.Log
import com.calmperson.api.gl.context.OnRenderGlContext
import com.calmperson.api.gl.executor.OnRenderGlContextExecutor
import com.calmperson.impl.gl.context.OnRenderGlContextImpl
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.CountDownLatch

class OnRenderGlContextExecutorImpl(
    val name: String
) : OnRenderGlContextExecutor, GlContextExecutorImpl(name) {

    override val glContext: OnRenderGlContext
        get() = _glContext

    private lateinit var _glContext: OnRenderGlContext

    override fun initialize(surface: Any) {
        if (isContextInitialized) {
            throw IllegalStateException("${this::class.simpleName} is already initialized.")
        }

        val initLatch = CountDownLatch(1)
        scope.launch {
            _glContext = OnRenderGlContextImpl()
            _glContext.initialize()
            _glContext.setSurface(surface)
            _glContext.makeContextCurrent()
            initLatch.countDown()
        }
        initLatch.await()
        isContextInitialized = true
    }

    override suspend fun eglSwapBuffers() = withContext(dispatcher) {
        assertInitialized()
        _glContext.eglSwapBuffers()
    }

    override suspend fun release() {
        assertInitialized()

        job.cancelAndJoin()
        executor.shutdown()
        _glContext.destroy()

        Log.i(this::class.simpleName, "Has been released.")
    }

}