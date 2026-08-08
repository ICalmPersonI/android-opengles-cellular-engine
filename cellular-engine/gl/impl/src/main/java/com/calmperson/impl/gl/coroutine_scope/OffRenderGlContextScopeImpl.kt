package com.calmperson.impl.gl.coroutine_scope

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.impl.gl.deferred_deletion_queue.DeferredDeletionQueueImpl
import java.util.concurrent.Executors

internal class OffRenderGlContextScopeImpl : GlContextScopeImpl(
    executor = Executors.newSingleThreadExecutor { Thread(it, "OffRenderThread") },
    mainLoopBaseDelayMs = 10L,
    deferredDeletionQueue = DeferredDeletionQueueImpl(OffRenderGlContextScope::class.simpleName!!)
), OffRenderGlContextScope