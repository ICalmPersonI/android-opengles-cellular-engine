package com.calmperson.core.spatialgrid

import com.calmperson.core.triplebuffer.ThreadSafeTripleBuffer
import com.calmperson.spatial_grid_processor.SpatialGridUtils

public class SpatialGridTripleBuffer(
    private val id: Short,
    gridWidthInChunks: Int, gridHeightInChunks: Int,
    spatialGridUtils: SpatialGridUtils
) : ThreadSafeTripleBuffer<SpatialGrid, MutableSpatialGrid>() {

    override var active: SpatialGrid = MutableSpatialGrid(gridWidthInChunks, gridHeightInChunks, spatialGridUtils)
    override var pending: SpatialGrid = MutableSpatialGrid(gridWidthInChunks, gridHeightInChunks, spatialGridUtils)
    override val back: MutableSpatialGrid = MutableSpatialGrid(gridWidthInChunks, gridHeightInChunks, spatialGridUtils)


    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SpatialGridTripleBuffer) return false
        return id == other.id
    }

    override fun hashCode(): Int {
        return id.toInt()
    }

    public fun getCurrentReadBuffer(): SpatialGrid {
        return if (hasChanged.get()) pending else active
    }

}