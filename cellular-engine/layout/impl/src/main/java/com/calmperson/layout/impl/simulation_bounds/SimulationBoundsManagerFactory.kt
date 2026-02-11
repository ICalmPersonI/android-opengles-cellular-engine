package com.calmperson.layout.impl.simulation_bounds

import com.calmperson.layout.api.SimulationBoundsManager
import com.calmperson.layout.impl.aabbtree.AABBTreeTripleBuffer

object SimulationBoundsManagerFactory {

    fun create(): SimulationBoundsManager {
        return SimulationBoundsManagerImpl(
            repository = SimulationBoundsRepository(),
            aabbTreeTripleBuffer = AABBTreeTripleBuffer()
        )
    }
}