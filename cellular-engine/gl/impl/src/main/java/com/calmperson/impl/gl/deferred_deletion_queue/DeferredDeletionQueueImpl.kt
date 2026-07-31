package com.calmperson.impl.gl.deferred_deletion_queue

import android.util.Log
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.gl_object.GlObject
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class DeferredDeletionQueueImpl : DeferredDeletionQueue {

    private val queue = ArrayDeque<GlObject>()

    private val mutex = Mutex()

    companion object {
        private val TAG = DeferredDeletionQueue ::class.simpleName!!
    }

    override suspend fun enqueue(vararg glObject: GlObject): Unit = mutex.withLock {
        if (glObject.isEmpty()) return

        val addedStats = glObject
            .groupingBy { it::class.simpleName ?: "UnknownGlObject" }
            .eachCount()

        queue.addAll(glObject)

        Log.i(TAG, "Enqueued ${glObject.size} objects. Details: $addedStats | Total in queue: ${queue.size}")
    }

    override suspend fun flush(): Unit = mutex.withLock {
        if (queue.isEmpty()) return

        val totalObjects = queue.size

        val objectsStats = queue
            .groupingBy { it::class.simpleName ?: "UnknownGlObject" }
            .eachCount()

        while (queue.isNotEmpty()) {
            val obj = queue.removeLast()
            obj.destroy()
        }

        Log.i(TAG, "Flushed $totalObjects objects. Details: $objectsStats")
    }
}