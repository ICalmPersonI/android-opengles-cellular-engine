package com.calmperson.impl.gl.coroutine_scope

import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.impl.gl.deferred_deletion_queue.DeferredDeletionQueueImpl
import java.util.concurrent.Executors

internal class OnRenderGlContextScopeImpl : GlContextScopeImpl(
    executor = Executors.newSingleThreadExecutor { Thread(it, "OnRenderThread") },
    mainLoopBaseDelayMs = 0L,
    deferredDeletionQueue = DeferredDeletionQueueImpl(OnRenderGlContextScope::class.simpleName!!)
), OnRenderGlContextScope