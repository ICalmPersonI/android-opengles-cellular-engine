package com.calmperson.layout.impl.simulation_bounds

import com.calmperson.layout.api.SimulationBoundsManager
import com.calmperson.layout.dynamic_tree.api.DynamicTree
import com.calmperson.layout.dynamic_tree.api.PlacementResolver
import com.calmperson.local_storage.api.file.FileReader
import com.calmperson.local_storage.api.file.FileWriter

object SimulationBoundsManagerFactory {

    fun create(
        dynamicTree: DynamicTree,
        placementResolver: PlacementResolver,
        fileReader: FileReader,
        fileWriter: FileWriter
    ): SimulationBoundsManager {
        return SimulationBoundsManagerImpl(
            repository = SimulationBoundsLocalRepository(
                version = 1,
                fileReader = fileReader,
                fileWriter = fileWriter
            ),
            dynamicTree = dynamicTree,
            placementResolver = placementResolver
        )
    }
}