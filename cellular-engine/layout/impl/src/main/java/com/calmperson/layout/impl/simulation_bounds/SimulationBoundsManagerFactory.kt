package com.calmperson.layout.impl.simulation_bounds

import com.calmperson.layout.api.SimulationBoundsManager
import com.calmperson.layout.dynamic_tree.api.DynamicTree
import com.calmperson.layout.dynamic_tree.api.PlacementResolver

object SimulationBoundsManagerFactory {

    fun create(dynamicTree: DynamicTree, placementResolver: PlacementResolver): SimulationBoundsManager {
        return SimulationBoundsManagerImpl(
            repository = SimulationBoundsRepository(),
            dynamicTree = dynamicTree,
            placementResolver = placementResolver
        )
    }
}