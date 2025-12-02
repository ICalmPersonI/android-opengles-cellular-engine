package com.calmperson.core.simulation.inputbuffer

import com.calmperson.core.triplebuffer.ThreadSafeTripleBuffer

public class SimulationInputTripleBuffer(
    private val id: Short,
    factory: () -> MutableSimulationInputBuffer
) : ThreadSafeTripleBuffer<SimulationInputBufferImpl, MutableSimulationInputBuffer>() {

    override var active: MutableSimulationInputBuffer = factory()
    override var pending: MutableSimulationInputBuffer = factory()
    override val back: MutableSimulationInputBuffer = factory()

    public fun clear() {
        pending.clear()
        back.clear()
        hasChanged.set(true)
    }

    override fun update() {
        pending.merge(back)
        hasChanged.set(true)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SimulationInputTripleBuffer) return false
        return id == other.id
    }

    override fun hashCode(): Int {
        return id.toInt()
    }

}