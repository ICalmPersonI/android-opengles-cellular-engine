package com.calmperson.cellularengine.domain.spatialgrid

import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer

public class SpatialGridTripleBuffer(
    private val id: Short,
    gridWidthInChunks: Int, gridHeightInChunks: Int
) : ThreadSafeTripleBuffer<SpatialGrid, MutableSpatialGrid>() {

    override var active: SpatialGrid = MutableSpatialGrid(gridWidthInChunks, gridHeightInChunks)
    override var pending: SpatialGrid = MutableSpatialGrid(gridWidthInChunks, gridHeightInChunks)
    override val back: MutableSpatialGrid = MutableSpatialGrid(gridWidthInChunks, gridHeightInChunks)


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