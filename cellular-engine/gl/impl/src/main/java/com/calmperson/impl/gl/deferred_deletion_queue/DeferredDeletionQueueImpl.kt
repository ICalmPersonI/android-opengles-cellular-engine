package com.calmperson.impl.gl.deferred_deletion_queue

import android.util.Log
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.gl_object.GlObject
import java.util.concurrent.ConcurrentLinkedQueue

class DeferredDeletionQueueImpl(
    private val glContextScopeTag: String
) : DeferredDeletionQueue {

    private val queue = ConcurrentLinkedQueue<GlObject>()

    override fun enqueue(vararg glObject: GlObject) {
        if (glObject.isEmpty()) return

        val addedStats = glObject
            .groupingBy { it::class.simpleName ?: "UnknownGlObject" }
            .eachCount()

        queue.addAll(glObject)

        Log.i(glContextScopeTag, "Enqueued ${glObject.size} objects. Details: $addedStats | Total in queue: ${queue.size}")
    }

    override fun flush() {
        if (queue.isEmpty()) return

        val totalObjects = queue.size

        val objectsStats = queue
            .groupingBy { it::class.simpleName ?: "UnknownGlObject" }
            .eachCount()

        while (queue.isNotEmpty()) {
            val obj = queue.poll() ?: throw IllegalStateException()
            obj.destroy()
        }

        Log.i(glContextScopeTag, "Flushed $totalObjects objects from queue. Details: $objectsStats")
    }

}