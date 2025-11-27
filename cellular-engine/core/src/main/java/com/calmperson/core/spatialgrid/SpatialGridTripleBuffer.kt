package com.calmperson.core.spatialgrid

import com.calmperson.core.triplebuffer.ThreadSafeTripleBuffer

public class SpatialGridTripleBuffer(
    private val id: Short,
    factory: () -> MutableSpatialGrid,
) : ThreadSafeTripleBuffer<SpatialGrid, MutableSpatialGrid>() {

    override var active: SpatialGrid = factory.invoke()
    override var pending: SpatialGrid = factory.invoke()
    override val back: MutableSpatialGrid = factory.invoke()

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