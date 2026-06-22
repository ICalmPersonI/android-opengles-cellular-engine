package com.calmperson.cellular_engine.dependencies

import com.calmperson.layout.api.SpatialGridBoundsManager

interface SpatialGridBoundsManagerCreator {
    fun create(): SpatialGridBoundsManager
}