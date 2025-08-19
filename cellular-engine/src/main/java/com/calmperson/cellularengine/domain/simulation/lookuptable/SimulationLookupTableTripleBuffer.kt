package com.calmperson.cellularengine.domain.simulation.lookuptable

import com.calmperson.cellularengine.domain.triplebuffer.TripleBuffer
import com.calmperson.cellularengine.domain.triplebuffer.TripleBufferActiveBufferValueProvider
import java.util.concurrent.atomic.AtomicReference

public class SimulationLookupTableTripleBuffer :
    TripleBuffer<SimulationLookupTable, MutableSimulationLookupTable>(),
    TripleBufferActiveBufferValueProvider<SimulationLookupTable> {

    override val _active: AtomicReference<SimulationLookupTable> =
        AtomicReference(MutableSimulationLookupTable())
    override var pending: SimulationLookupTable = MutableSimulationLookupTable()
    override val modifier: MutableSimulationLookupTable = MutableSimulationLookupTable()

    override fun update() {
        (pending as MutableSimulationLookupTable).replace(modifier)
        hasChanged.set(true)
    }

    override fun getActiveBuffer(): SimulationLookupTable {
        return _active.get()
    }
}