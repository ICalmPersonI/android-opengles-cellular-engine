package com.calmperson.simulation.impl

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal object SimulationIdGenerator {
    private val mutex = Mutex()
    private var counter = 0L
    private var previousTimestamp = System.currentTimeMillis()

    suspend fun generateId(): Long = mutex.withLock {
        var timestamp = System.currentTimeMillis()

        if (timestamp < previousTimestamp) {
            timestamp = previousTimestamp
        }

        if (previousTimestamp == timestamp) {
            counter++
        } else {
            counter = 0
        }

        previousTimestamp = timestamp
        return (timestamp shl 16) or counter
    }
}