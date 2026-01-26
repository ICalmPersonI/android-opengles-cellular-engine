package com.calmperson.simulation.impl.input_buffer

import com.calmperson.simulation.api.simulation.input_buffer.SimulationInputBuffer
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer

public class SimulationInputTripleBuffer(
    factory: () -> SimulationInputBufferImpl
) : ThreadSafeTripleBuffer<SimulationInputBuffer, SimulationInputBufferImpl>() {

    override var active: SimulationInputBufferImpl = factory()
    override var pending: SimulationInputBufferImpl = factory()
    override val back: SimulationInputBufferImpl = factory()

    fun clear() {
        pending.clear()
        back.clear()
        hasChanged.set(true)
    }

    override fun update() {
        back.copy(pending)
        hasChanged.set(true)
    }

    override fun dispose() {
    }

}