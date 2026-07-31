package com.calmperson.gl.session.impl

import com.calmperson.api.gl.coroutine_scope.GlContextScopeFactory
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueueFactory
import com.calmperson.api.gl.gl_object.context.GlContextFactory
import com.calmperson.api.gl.gl_object.context.OffRenderGlContext
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.api.gl.off_render_processor.OffRenderProcessorFactory
import com.calmperson.gl.session.api.GlSession
import com.calmperson.gl.session.api.GlSessionModule
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

class GlSessionImpl(
    private val glContextFactory: GlContextFactory,
    private val glContextScopeFactory: GlContextScopeFactory,
    private val offRenderProcessorFactory: OffRenderProcessorFactory,
    private val deferredDeletionQueueFactory: DeferredDeletionQueueFactory,
    private val modules: List<GlSessionModule>
) : GlSession {

    private var deferredDeletionQueue: DeferredDeletionQueue? = null
    private var onRenderGlContext: OnRenderGlContext? = null
    private var offRenderGlContext: OffRenderGlContext? = null
    private var onRenderGlContextScope: OnRenderGlContextScope? = null
    private var offRenderGlContextScope: OffRenderGlContextScope? = null
    private var offRenderProcessor: OffRenderProcessor? = null


    override fun attachSurface(surface: Any) = runBlocking {
        withContext(onRenderGlContextScope!!.coroutineContext) {
            onRenderGlContext!!.attachSurface(surface)
        }
    }

    override fun detachSurface() = runBlocking {
        withContext(onRenderGlContextScope!!.coroutineContext) {
            onRenderGlContext!!.detachSurface()
        }
    }

    override fun onCreate() = runBlocking {
        val _deferredDeletionQueue = deferredDeletionQueueFactory.create()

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
                _offRenderProcessor,
                _deferredDeletionQueue
            )
        }

        deferredDeletionQueue = _deferredDeletionQueue

        onRenderGlContextScope = _onRenderGlContextScope
        offRenderGlContextScope = _offRenderGlContextScope

        onRenderGlContext = _onRenderGlContext
        offRenderGlContext = _offRenderGlContext

        offRenderProcessor = _offRenderProcessor
    }

    override fun onDestroy() = runBlocking {
        val _deferredDeletionQueue = deferredDeletionQueue ?: throw IllegalStateException()

        val _onRenderGlContextScope = onRenderGlContextScope ?: throw IllegalStateException()
        val _offRenderGlContextScope = offRenderGlContextScope ?: throw IllegalStateException()

        val _onRenderGlContext = onRenderGlContext ?: throw IllegalStateException()
        val _offRenderGlContext = offRenderGlContext ?: throw IllegalStateException()

        val _offRenderProcessor = offRenderProcessor ?: throw IllegalStateException()

        withContext(_offRenderGlContextScope.coroutineContext) {
            _offRenderProcessor.release()
            _deferredDeletionQueue.flush()
        }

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

    override suspend fun scaleOffRenderProcessorFrequency(factorFactor: Float) {
        offRenderProcessor?.scaleDelay(factorFactor)
    }

}