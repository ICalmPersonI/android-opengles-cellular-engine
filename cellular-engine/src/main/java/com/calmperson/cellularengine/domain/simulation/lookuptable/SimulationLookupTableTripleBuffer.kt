package com.calmperson.cellularengine.domain.simulation.lookuptable

import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer

public class SimulationLookupTableTripleBuffer : ThreadSafeTripleBuffer<SimulationLookupTable, MutableSimulationLookupTable>() {

    override var active: SimulationLookupTable = MutableSimulationLookupTable()
    override var pending: SimulationLookupTable = MutableSimulationLookupTable()
    override val modifier: MutableSimulationLookupTable = MutableSimulationLookupTable()

    override fun swap() {
        if (!hasChanged.get()) return
        val temp = active
        active = pending
        pending = temp

        hasChanged.set(false)
    }

    override fun update() {
        (pending as MutableSimulationLookupTable).replace(modifier)
        hasChanged.set(true)
    }

}