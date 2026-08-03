package com.calmperson.impl.gl.coroutine_score

import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.impl.gl.deferred_deletion_queue.DeferredDeletionQueueImpl
import java.util.concurrent.Executors

internal class OnRenderGlContextScopeImpl : GlContextScopeImpl(
    executor = Executors.newSingleThreadExecutor { Thread(it, "OnRenderThread") },
    deferredDeletionQueue = DeferredDeletionQueueImpl(OnRenderGlContextScope::class.simpleName!!)
), OnRenderGlContextScope