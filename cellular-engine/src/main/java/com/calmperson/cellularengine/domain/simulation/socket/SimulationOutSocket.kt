package com.calmperson.cellularengine.domain.simulation.socket

import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer

public class SimulationOutSocket(
    public val simulationId: Short,
    public val socketSide: SimulationSocketSide,
    size: Int
) {

    public val buffer: ThreadSafeTripleBuffer<SocketBuffer, MutableSocketBuffer> = object : ThreadSafeTripleBuffer<SocketBuffer, MutableSocketBuffer>() {
        override var active: SocketBuffer = SocketBuffer(size)
        override var pending: SocketBuffer = SocketBuffer(size)
        override val back: MutableSocketBuffer = MutableSocketBuffer(size)
    }

    private var isLock = false

    public fun lock() {
        isLock = true
    }

    public fun unlock() {
        isLock = false
    }

    public fun isLock(): Boolean = isLock

}