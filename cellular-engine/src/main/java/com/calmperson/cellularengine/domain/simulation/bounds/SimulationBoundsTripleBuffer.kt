package com.calmperson.cellularengine.domain.simulation.bounds

import com.calmperson.cellularengine.domain.quadtree.MutableQuadtree
import com.calmperson.cellularengine.domain.quadtree.Quadtree
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer

public class SimulationBoundsTripleBuffer : ThreadSafeTripleBuffer<Quadtree<SimulationBounds>, MutableQuadtree<MutableSimulationBounds>>() {

    override var active: Quadtree<SimulationBounds> = Quadtree<SimulationBounds>()
    override var pending: Quadtree<SimulationBounds> = Quadtree<SimulationBounds>()
    override val back: MutableQuadtree<MutableSimulationBounds> = MutableQuadtree()

}