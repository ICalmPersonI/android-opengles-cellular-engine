package com.calmperson.api.gl.session

import com.calmperson.api.gl.coroutine_scope.GlContextScopeFactory
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.context.GlContextFactory
import com.calmperson.api.gl.gl_object.context.OffRenderGlContext
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.api.gl.off_render_processor.OffRenderProcessorFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * Provides a session with resources for GL operations.
 *
 * Lifecycle:
 * - Resources are created in [onCreate] and must be released in [onDestroy].
 * - Objects should be created after calling [onCreate] and destroyed before calling [onDestroy].
 *
 * Accessing session-bound resources (e.g., [coroutineScope]) is only valid
 * between [onCreate] and [onDestroy].
 *
 * The provided [coroutineScope] is bound to the session lifecycle and is the
 * recommended way to launch coroutines tied to this session. However, depending
 * on the use case, other scopes may also be used if lifecycle constraints are
 * properly respected.
 *
 * Access outside of the valid lifecycle range will result in an [GlSessionNotActiveException].
 */
abstract class GlSession(
    private val glContextFactory: GlContextFactory,
    private val glContextScopeFactory: GlContextScopeFactory,
    private val offRenderProcessorFactory: OffRenderProcessorFactory
) {

    class GlSessionNotActiveException(
        className: String
    ) : IllegalStateException("$className is only available between onCreate and onDestroy")

    private class GlSessionCoroutineScope : CoroutineScope {
        private val job = SupervisorJob()
        override val coroutineContext = Dispatchers.Main + job

        fun release() {
            job.invokeOnCompletion { throwable ->
                throwable?.printStackTrace()
            }
            job.cancel()
        }
    }

    private var _onRenderGlContext: OnRenderGlContext? = null
    private var _offRenderGlContext: OffRenderGlContext? = null
    private var _onRenderGlContextScope: OnRenderGlContextScope? = null
    private var _offRenderGlContextScope: OffRenderGlContextScope? = null
    private var _offRenderProcessor: OffRenderProcessor? = null
    private var _coroutineScope: GlSessionCoroutineScope? = null


    /**
     * @throws GlSessionNotActiveException if accessed outside of the valid lifecycle range
     * (before initialization or after destruction).
     */
    protected val onRenderGlContext: OnRenderGlContext
        get() = _onRenderGlContext ?: throw GlSessionNotActiveException(OnRenderGlContext::class.simpleName!!)

    /**
     * @throws GlSessionNotActiveException if accessed outside of the valid lifecycle range
     * (before initialization or after destruction).
     */
    protected val offRenderGlContext: OffRenderGlContext
        get() = _offRenderGlContext ?: throw GlSessionNotActiveException(OffRenderGlContext::class.simpleName!!)

    /**
     * @throws GlSessionNotActiveException if accessed outside of the valid lifecycle range
     * (before initialization or after destruction).
     */
    protected val onRenderGlContextScope: OnRenderGlContextScope
        get() = _onRenderGlContextScope ?: throw GlSessionNotActiveException(OnRenderGlContextScope::class.simpleName!!)

    /**
     * @throws GlSessionNotActiveException if accessed outside of the valid lifecycle range
     * (before initialization or after destruction).
     */
    protected val offRenderGlContextScope: OffRenderGlContextScope
        get() = _offRenderGlContextScope ?: throw GlSessionNotActiveException(OffRenderGlContextScope::class.simpleName!!)

    /**
     * @throws GlSessionNotActiveException if accessed outside of the valid lifecycle range
     * (before initialization or after destruction).
     */
    protected val offRenderProcessor: OffRenderProcessor
        get() = _offRenderProcessor ?: throw GlSessionNotActiveException(OffRenderProcessor::class.simpleName!!)

    /**
     * The GLSession scope. You can safely use it to launch coroutines.
     *
     * This scope is bound to the session lifecycle and is only available after [onCreate]
     * and before [onDestroy].
     *
     * @throws GlSessionNotActiveException if accessed outside of the valid lifecycle range
     * (before initialization or after destruction).
     */
    val coroutineScope: CoroutineScope
        get() = _coroutineScope ?: throw GlSessionNotActiveException(GlSessionCoroutineScope::class.simpleName!!)


    /**
     * GL session with a defined lifecycle.
     * Resources are valid only between [onCreate] and [onDestroy].
     */
    open fun onCreate(surface: Any) {
        _onRenderGlContextScope = glContextScopeFactory.createOnRenderGlContextScope()
        _offRenderGlContextScope = glContextScopeFactory.createOffRenderGlContextScope()

        _onRenderGlContext = glContextFactory.createOnRenderGlContext()
        _offRenderGlContext = glContextFactory.createOffRenderGlContext()

        _offRenderProcessor = offRenderProcessorFactory.create(
            offRenderGlContextScope = _offRenderGlContextScope!!
        )

        runBlocking {
            _onRenderGlContextScope!!.launch { _onRenderGlContext!!.initialize(surface) }.join()
            _offRenderGlContextScope!!.launch { _offRenderGlContext!!.initialize(_onRenderGlContext!!) }.join()
        }

        _coroutineScope = GlSessionCoroutineScope()
    }


    /**
     * GL session with a defined lifecycle.
     * Resources are valid only between [onCreate] and [onDestroy].
     *
     * [releaseOffRenderProcessor] must be called before [onDestroy] is called.
     */
    open fun onDestroy() {
        _coroutineScope?.release()

        runBlocking {
            _offRenderGlContextScope?.launch { _offRenderGlContext?.destroy() }?.join()
            _onRenderGlContextScope?.launch { _onRenderGlContext?.destroy() }?.join()
        }

        _offRenderGlContextScope?.release()
        _onRenderGlContextScope?.release()

        _onRenderGlContext = null
        _offRenderGlContext = null
        _onRenderGlContextScope = null
        _offRenderGlContextScope = null
    }

    /**
     * [OffRenderProcessor] should be released first in order to release all tasks and the processor itself.
     *
     * @see [OffRenderProcessor]
     */
    protected suspend fun releaseOffRenderProcessor() = _offRenderGlContextScope?.launch {
        _offRenderProcessor?.release()
        _offRenderProcessor = null
    }?.join()

}