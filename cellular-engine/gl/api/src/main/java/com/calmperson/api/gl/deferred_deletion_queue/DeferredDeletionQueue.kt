package com.calmperson.api.gl.deferred_deletion_queue

import com.calmperson.api.gl.gl_object.GlObject

interface DeferredDeletionQueue {
    fun enqueue(vararg glObject: GlObject)
    fun flush()
}