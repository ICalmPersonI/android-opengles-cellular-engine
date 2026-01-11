package com.calmperson.impl.core.spatial_grid

import com.calmperson.impl.core.triple_buffer.ThreadSafeTripleBuffer
import com.calmperson.api.spatial_grid.SpatialGrid
import com.calmperson.api.spatial_grid.MutableSpatialGrid
import java.util.UUID

public class SpatialGridTripleBuffer(
    private val id: UUID,
    factory: () -> MutableSpatialGrid,
) : ThreadSafeTripleBuffer<SpatialGrid, MutableSpatialGrid>() {

    override var active: MutableSpatialGrid = factory.invoke()
    override var pending: MutableSpatialGrid = factory.invoke()
    override val back: MutableSpatialGrid = factory.invoke()

    override fun update() {
        pending.merge(back)
        hasChanged.set(true)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SpatialGridTripleBuffer) return false
        return id == other.id
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }

    public fun getCurrentReadBuffer(): SpatialGrid {
        return if (hasChanged.get()) pending else active
    }

    public fun dispose() {
        this.active.destroy()
        this.pending.destroy()
        this.back.destroy()
    }

}