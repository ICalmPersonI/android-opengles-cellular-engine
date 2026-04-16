package com.calmperson.simulation.impl.long_id

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal object LongId {

    private val mutex = Mutex()

    private var counter = 0L

    private var previousTimestamp = System.currentTimeMillis()

    suspend fun generateId(): Long = mutex.withLock {
        val timestamp = System.currentTimeMillis()

        if (previousTimestamp == timestamp) {
            counter++
        } else {
            counter = 0
        }

        previousTimestamp = timestamp

        return (timestamp shl 16) or counter
    }

}