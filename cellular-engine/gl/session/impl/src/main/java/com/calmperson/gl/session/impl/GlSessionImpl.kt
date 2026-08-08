package com.calmperson.gl.session.impl

import com.calmperson.api.gl.coroutine_scope.GlContextScopeFactory
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.context.GlContextFactory
import com.calmperson.api.gl.gl_object.context.GlContextStatus
import com.calmperson.api.gl.gl_object.context.OffRenderGlContext
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.api.gl.gl_object.factory.GlObjectFactory
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.api.gl.off_render_processor.OffRenderProcessorFactory
import com.calmperson.gl.session.api.GlSession
import com.calmperson.gl.session.api.GlSessionModule
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.runBlocking

class GlSessionImpl(
    private val glContextFactory: GlContextFactory,
    private val glContextScopeFactory: GlContextScopeFactory,
    private val offRenderProcessorFactory: OffRenderProcessorFactory,
    private val glObjectFactory: GlObjectFactory,
    private val modules: List<GlSessionModule>
) : GlSession {

    private val _contextStatus: MutableSharedFlow<GlContextStatus> = MutableSharedFlow()
    override val contextStatus: SharedFlow<GlContextStatus>
        get() = _contextStatus.asSharedFlow()

    private var _maxAvailableTextureSize: Int? = null
    override val maxAvailableTextureSize: Int
        get() = _maxAvailableTextureSize ?: throw IllegalStateException()

    private var onRenderGlContext: OnRenderGlContext? = null
    private var offRenderGlContext: OffRenderGlContext? = null
    private var onRenderGlContextScope: OnRenderGlContextScope? = null
    private var offRenderGlContextScope: OffRenderGlContextScope? = null
    private var offRenderProcessor: OffRenderProcessor? = null


    override fun attachSurface(surface: Any) = runBlocking {
        onRenderGlContextScope!!.execute {
            onRenderGlContext!!.attachSurface(surface)
        }
    }

    override fun detachSurface() = runBlocking {
        onRenderGlContextScope!!.execute {
            onRenderGlContext!!.detachSurface()
        }
    }

    override fun onCreate() = runBlocking {
        val _onRenderGlContextScope = glContextScopeFactory.createOnRenderGlContextScope()
        val _offRenderGlContextScope = glContextScopeFactory.createOffRenderGlContextScope()

        val _onRenderGlContext = glContextFactory.createOnRenderGlContext()
        val _offRenderGlContext = glContextFactory.createOffRenderGlContext()

        val _offRenderProcessor = offRenderProcessorFactory.create(
            offRenderGlContextScope = _offRenderGlContextScope,
            glObjectFactory = glObjectFactory
        )


        _onRenderGlContextScope.execute { _onRenderGlContext.initialize() }
        _offRenderGlContextScope.execute { _offRenderGlContext.initialize(_onRenderGlContext) }

        _maxAvailableTextureSize = _offRenderGlContextScope.execute { glObjectFactory.getGl3().getMaxTextureSize() }

        for (module in modules) {
            module.create(
                onRenderGlContext = _onRenderGlContext,
                offRenderGlContext = _offRenderGlContext,
                onRenderGlContextScope = _onRenderGlContextScope,
                offRenderGlContextScope = _offRenderGlContextScope,
                offRenderProcessor = _offRenderProcessor,
                contextStatusSharedFlow =  _contextStatus
            )
        }

        onRenderGlContextScope = _onRenderGlContextScope
        offRenderGlContextScope = _offRenderGlContextScope

        onRenderGlContext = _onRenderGlContext
        offRenderGlContext = _offRenderGlContext

        offRenderProcessor = _offRenderProcessor
    }

    override fun onDestroy() = runBlocking {
        val _onRenderGlContextScope = onRenderGlContextScope ?: throw IllegalStateException()
        val _offRenderGlContextScope = offRenderGlContextScope ?: throw IllegalStateException()

        val _onRenderGlContext = onRenderGlContext ?: throw IllegalStateException()
        val _offRenderGlContext = offRenderGlContext ?: throw IllegalStateException()

        val _offRenderProcessor = offRenderProcessor ?: throw IllegalStateException()

        for (module in modules) {
            module.destroy(_onRenderGlContextScope, _offRenderGlContextScope)
        }

        if (_onRenderGlContextScope.isMainLoopActive()) {
            throw IllegalStateException("${OnRenderGlContextScope::class.simpleName!!} main loop must not be active at this stage.")
        }
        if (_offRenderGlContextScope.isMainLoopActive()) {
            throw IllegalStateException("${OffRenderGlContextScope::class.simpleName!!} main loop must not be active at this stage.")
        }

        _offRenderProcessor.release()

        _offRenderGlContextScope.execute {
            _offRenderGlContextScope.deferredDeletionQueue.flush()
            _offRenderGlContext.destroy()
        }
        _onRenderGlContextScope.execute {
            _onRenderGlContextScope.deferredDeletionQueue.flush()
            _onRenderGlContext.destroy()
        }

        _offRenderGlContextScope.shutdown()
        _onRenderGlContextScope.shutdown()

        onRenderGlContext = null
        offRenderGlContext = null
        onRenderGlContextScope = null
        offRenderGlContextScope = null
        offRenderProcessor = null
    }

    override fun scaleOffRenderScopeMainLoopDelay(scale: Float) {
        offRenderGlContextScope?.scaleMainLoopDelayMs(scale)
    }

}