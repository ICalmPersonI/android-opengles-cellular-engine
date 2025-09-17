package com.calmperson.cellularengine.domain.simulation.socket

import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer

public class SimulationOutSocket(size: Int) {

    public val buffer: ThreadSafeTripleBuffer<SocketBuffer, MutableSocketBuffer> = object : ThreadSafeTripleBuffer<SocketBuffer, MutableSocketBuffer>() {
        override var active: SocketBuffer = SocketBuffer(size)
        override var pending: SocketBuffer = SocketBuffer(size)
        override val back: MutableSocketBuffer = MutableSocketBuffer(size)
    }

}