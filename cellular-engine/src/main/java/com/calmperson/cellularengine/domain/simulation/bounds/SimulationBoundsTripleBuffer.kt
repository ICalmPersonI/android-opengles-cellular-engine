package com.calmperson.cellularengine.domain.simulation.bounds

import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer

public class SimulationBoundsTripleBuffer : ThreadSafeTripleBuffer<SimulationBoundsLookup, MutableSimulationBoundsLookup>() {

    override var active: SimulationBoundsLookup = MutableSimulationBoundsLookup()
    override var pending: SimulationBoundsLookup = MutableSimulationBoundsLookup()
    override val modifier: MutableSimulationBoundsLookup = MutableSimulationBoundsLookup()

    override fun swap() {
        if (!hasChanged.get()) return
        val temp = active
        active = pending
        pending = temp

        hasChanged.set(false)
    }

    override fun update() {
        pending.copy(modifier)
        hasChanged.set(true)
    }
}