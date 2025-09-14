package com.calmperson.cellularengine.domain.simulation.bounds

import com.calmperson.cellularengine.domain.quadtree.MutableQuadtree
import com.calmperson.cellularengine.domain.quadtree.Quadtree
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer

public class SimulationBoundsTripleBuffer : ThreadSafeTripleBuffer<Quadtree<SimulationBounds>, MutableQuadtree<MutableSimulationBounds>>() {

    override var active: Quadtree<SimulationBounds> = Quadtree.create<SimulationBounds>()
    override var pending: Quadtree<SimulationBounds> = Quadtree.create<SimulationBounds>()
    override val back: MutableQuadtree<MutableSimulationBounds> = MutableQuadtree()

    override fun swap() {
        if (!hasChanged.get()) return
        val temp = active
        active = pending
        pending = temp

        hasChanged.set(false)
    }

    override fun update() {
        pending.copyFrom(back)
        hasChanged.set(true)
    }
}