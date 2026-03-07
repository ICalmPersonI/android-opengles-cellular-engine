package com.calmperson.layout.impl.spatial_grid_bounds

import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.layout.dynamic_tree.api.DynamicTree
import com.calmperson.layout.dynamic_tree.api.PlacementResolver
import com.calmperson.layout.impl.SpatialGridBoundsLocalRepository
import com.calmperson.layout.impl.SpatialGridBoundsManagerImpl
import com.calmperson.local_storage.api.file.FileReader
import com.calmperson.local_storage.api.file.FileWriter

object SpatialGridBoundsManagerFactory {

    fun create(
        dynamicTree: DynamicTree,
        placementResolver: PlacementResolver,
        fileReader: FileReader,
        fileWriter: FileWriter
    ): SpatialGridBoundsManager {
        return SpatialGridBoundsManagerImpl(
            repository = SpatialGridBoundsLocalRepository(
                version = 1,
                fileReader = fileReader,
                fileWriter = fileWriter
            ),
            dynamicTree = dynamicTree,
            placementResolver = placementResolver
        )
    }
}