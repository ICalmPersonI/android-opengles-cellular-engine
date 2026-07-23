package com.calmperson.layout.impl

import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.layout.dynamic_tree.api.DynamicTree
import com.calmperson.layout.dynamic_tree.api.PlacementResolver

object SpatialGridBoundsManagerFactory {

    fun create(
        dynamicTree: DynamicTree,
        placementResolver: PlacementResolver,
    ): SpatialGridBoundsManager {
        return SpatialGridBoundsManagerImpl(
            dynamicTree = dynamicTree,
            placementResolver = placementResolver
        )
    }
}