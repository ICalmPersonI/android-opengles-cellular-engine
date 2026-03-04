package com.calmperson.simulation.impl.long_id

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal object LongId {
    private val mutex = Mutex()

    suspend fun generateId(): Long = mutex.withLock {
        return System.currentTimeMillis()
    }
}