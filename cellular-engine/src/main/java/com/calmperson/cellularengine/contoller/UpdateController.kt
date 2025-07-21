package com.calmperson.cellularengine.contoller

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid

public interface UpdateController {
    public fun update(grid: SpatialGrid)
    public fun getCurrent(): SpatialGrid
}