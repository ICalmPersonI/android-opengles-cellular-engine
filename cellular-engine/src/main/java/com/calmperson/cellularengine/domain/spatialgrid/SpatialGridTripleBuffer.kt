package com.calmperson.cellularengine.domain.spatialgrid

import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer

public class SpatialGridTripleBuffer(
    private val id: Short,
    deadCellState: Byte, gridWidth: Int, gridHeight: Int, chunkSize: Int,
) : ThreadSafeTripleBuffer<SpatialGrid, MutableSpatialGrid>() {

    override var active: SpatialGrid = MutableSpatialGrid(deadCellState, gridWidth, gridHeight, chunkSize)
    override var pending: SpatialGrid = MutableSpatialGrid(deadCellState, gridWidth, gridHeight, chunkSize)
    override val back: MutableSpatialGrid = MutableSpatialGrid(deadCellState, gridWidth, gridHeight, chunkSize)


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