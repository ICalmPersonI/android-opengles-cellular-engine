package com.calmperson.gl.session.api

import com.calmperson.api.gl.gl_object.context.GlContextStatus
import kotlinx.coroutines.flow.SharedFlow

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
interface GlSession {

    val contextStatus: SharedFlow<GlContextStatus>
    val maxAvailableTextureSize: Int

    fun attachSurface(surface: Any)
    fun detachSurface()

    /**
     * GL session with a defined lifecycle.
     *
     * Resources are valid only within the lifecycle window:
     * from [onCreate] to [onDestroy].
     *
     * This method executes in a blocking manner using [kotlinx.coroutines.runBlocking].
     */
    fun onCreate()


    /**
     * GL session with a defined lifecycle.
     *
     * Resources are valid only within the lifecycle window:
     * from [onCreate] to [onDestroy].
     *
     * This method executes in a blocking manner using [kotlinx.coroutines.runBlocking].
     */
    fun onDestroy()

    fun scaleOffRenderProcessorFrequency(factorFactor: Float)

}