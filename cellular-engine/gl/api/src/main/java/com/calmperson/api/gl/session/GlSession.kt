package com.calmperson.api.gl.session

import com.calmperson.api.gl.coroutine_scope.GlContextScopeFactory
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.context.GlContextFactory
import com.calmperson.api.gl.gl_object.context.OffRenderGlContext
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.api.gl.off_render_processor.OffRenderProcessorFactory
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.lang.IllegalStateException

/**
 * Provides a GL session with managed resources for GL operations.
 *
 * To extend functionality, implement [GlSessionModule] and register it
 * in [GlSession].
 *
 * Resource lifecycle is handled automatically by the session.
 *
 * [GlSession] is responsible only for lifecycle management.
 *
 * @see GlSessionModule
 */
class GlSession(
    private val glContextFactory: GlContextFactory,
    private val glContextScopeFactory: GlContextScopeFactory,
    private val offRenderProcessorFactory: OffRenderProcessorFactory,
    private val modules: List<GlSessionModule>
) {

    private var onRenderGlContext: OnRenderGlContext? = null
    private var offRenderGlContext: OffRenderGlContext? = null
    private var onRenderGlContextScope: OnRenderGlContextScope? = null
    private var offRenderGlContextScope: OffRenderGlContextScope? = null
    private var offRenderProcessor: OffRenderProcessor? = null


    fun attachSurface(surface: Any) = runBlocking {
        withContext(onRenderGlContextScope!!.coroutineContext) {
            onRenderGlContext!!.attachSurface(surface)
        }
    }

    fun detachSurface() = runBlocking {
        withContext(onRenderGlContextScope!!.coroutineContext) {
            onRenderGlContext!!.detachSurface()
        }
    }

    /**
     * GL session with a defined lifecycle.
     *
     * Resources are valid only within the lifecycle window:
     * from [onCreate] to [onDestroy].
     *
     * This method executes in a blocking manner using [runBlocking].
     */
    fun onCreate() = runBlocking {
        val _onRenderGlContextScope = glContextScopeFactory.createOnRenderGlContextScope()
        val _offRenderGlContextScope = glContextScopeFactory.createOffRenderGlContextScope()

        val _onRenderGlContext = glContextFactory.createOnRenderGlContext()
        val _offRenderGlContext = glContextFactory.createOffRenderGlContext()

        val _offRenderProcessor = offRenderProcessorFactory.create(
            offRenderGlContextScope = _offRenderGlContextScope
        )


        withContext(_onRenderGlContextScope.coroutineContext) { _onRenderGlContext.initialize() }
        withContext(_offRenderGlContextScope.coroutineContext) {
            _offRenderGlContext.initialize(
                _onRenderGlContext
            )
        }

        for (module in modules) {
            module.create(
                _onRenderGlContext,
                _offRenderGlContext,
                _onRenderGlContextScope,
                _offRenderGlContextScope,
                _offRenderProcessor
            )
        }


        onRenderGlContextScope = _onRenderGlContextScope
        offRenderGlContextScope = _offRenderGlContextScope

        onRenderGlContext = _onRenderGlContext
        offRenderGlContext = _offRenderGlContext

        offRenderProcessor = _offRenderProcessor
    }


    /**
     * GL session with a defined lifecycle.
     *
     * Resources are valid only within the lifecycle window:
     * from [onCreate] to [onDestroy].
     *
     * This method executes in a blocking manner using [runBlocking].
     */
    fun onDestroy() = runBlocking {
        val _onRenderGlContextScope = onRenderGlContextScope ?: throw IllegalStateException()
        val _offRenderGlContextScope = offRenderGlContextScope ?: throw IllegalStateException()

        val _onRenderGlContext = onRenderGlContext ?: throw IllegalStateException()
        val _offRenderGlContext = offRenderGlContext ?: throw IllegalStateException()

        val _offRenderProcessor = offRenderProcessor ?: throw IllegalStateException()

        withContext(_offRenderGlContextScope.coroutineContext) { _offRenderProcessor.release() }

        for (module in modules) {
            module.destroy(_onRenderGlContextScope, _offRenderGlContextScope)
        }

        withContext(_offRenderGlContextScope.coroutineContext) { _offRenderGlContext.destroy() }
        withContext(_onRenderGlContextScope.coroutineContext) { _onRenderGlContext.destroy() }

        _offRenderGlContextScope.release()
        _onRenderGlContextScope.release()

        onRenderGlContext = null
        offRenderGlContext = null
        onRenderGlContextScope = null
        offRenderGlContextScope = null
        offRenderProcessor = null
    }

    suspend fun scaleOffRenderProcessorFrequency(factorFactor: Float) {
        offRenderProcessor?.scaleDelay(factorFactor)
    }

}