package com.calmperson.impl.gl.deferred_deletion_queue

import android.util.Log
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue.QueueType
import com.calmperson.api.gl.gl_object.GlObject
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class DeferredDeletionQueueImpl(
    private val onRenderGlContextScope: OnRenderGlContextScope,
    private val offRenderGlContextScope: OffRenderGlContextScope
) : DeferredDeletionQueue {

    private val onRenderQueue = ArrayDeque<GlObject>()
    private val offRenderQueue = ArrayDeque<GlObject>()

    private val mutex = Mutex()

    companion object {
        private val TAG = DeferredDeletionQueue::class.simpleName!!
    }

    override suspend fun enqueue(
        queueType: QueueType,
        vararg glObject: GlObject
    ): Unit = mutex.withLock {
        if (glObject.isEmpty()) return

        val addedStats = glObject
            .groupingBy { it::class.simpleName ?: "UnknownGlObject" }
            .eachCount()

        val (targetQueue, queueName) = when (queueType) {
            QueueType.OnRender -> onRenderQueue to queueType::class.simpleName!!
            QueueType.OffRender -> offRenderQueue to queueType::class.simpleName!!
        }

        targetQueue.addAll(glObject)

        Log.i(TAG, "Enqueued ${glObject.size} objects to $queueName queue. Details: $addedStats | Total in $queueName queue: ${targetQueue.size}")
    }

    override suspend fun flush(): Unit = mutex.withLock {
        if (onRenderQueue.isNotEmpty()) {
            withContext(onRenderGlContextScope.coroutineContext) {
                destroyObjects(onRenderQueue, QueueType.OnRender::class.simpleName!!)
            }
        }

        if (offRenderQueue.isNotEmpty()) {
            withContext(offRenderGlContextScope.coroutineContext) {
                destroyObjects(offRenderQueue, QueueType.OffRender::class.simpleName!!)
            }
        }
    }

    private fun destroyObjects(queue: ArrayDeque<GlObject>, queueName: String) {
        val totalObjects = queue.size

        val objectsStats = queue
            .groupingBy { it::class.simpleName ?: "UnknownGlObject" }
            .eachCount()

        while (queue.isNotEmpty()) {
            val obj = queue.removeLast()
            obj.destroy()
        }

        Log.i(TAG, "Flushed $totalObjects objects from $queueName queue. Details: $objectsStats")
    }

}