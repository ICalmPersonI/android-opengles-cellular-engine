package com.calmperson.spatial_grid.impl.instance

import com.calmperson.spatial_grid.api.SpatialGrid
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.sync.withLock

internal class SpatialGridTripleBuffer(
    factory: () -> SpatialGridImpl
) : ThreadSafeTripleBuffer<SpatialGrid, SpatialGridImpl>() {

    override var active: SpatialGridImpl = factory.invoke()
    override var pending: SpatialGridImpl = factory.invoke()
    override val back: SpatialGridImpl = factory.invoke()

    override suspend fun update() = mutex.withLock {
        back.swap(pending)
        hasChanged.set(true)
    }

    override suspend fun dispose() {
        active.dispose()
        pending.dispose()
        back.dispose()
    }

}