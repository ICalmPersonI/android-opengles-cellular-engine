package com.calmperson.spatial_grid.impl.grid

import com.calmperson.spatial_grid.api.grid.SpatialGrid
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer

public class SpatialGridTripleBuffer(
    factory: () -> MutableSpatialGrid,
) : ThreadSafeTripleBuffer<SpatialGrid, MutableSpatialGrid>() {

    override var active: MutableSpatialGrid = factory.invoke()
    override var pending: MutableSpatialGrid = factory.invoke()
    override val back: MutableSpatialGrid = factory.invoke()

    override fun update() {
        back.swap(pending)
        hasChanged.set(true)
    }

    public fun getCurrentReadBuffer(): SpatialGrid {
        return if (hasChanged.get()) pending else active
    }

    override fun dispose() {
        this.active.dispose()
        this.pending.dispose()
        this.back.dispose()
    }

}