package com.calmperson.spatial_grid.impl.input_buffer

import com.calmperson.spatial_grid.api.SpatialGridInputBuffer
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.sync.withLock

internal class SpatialGridInputTripleBuffer(
    factory: () -> SpatialGridInputBufferImpl
) : ThreadSafeTripleBuffer<SpatialGridInputBuffer, SpatialGridInputBufferImpl>() {

    override var active: SpatialGridInputBufferImpl = factory()
    override var pending: SpatialGridInputBufferImpl = factory()
    override val back: SpatialGridInputBufferImpl = factory()

    fun clear() {
        pending.clear()
        back.clear()
        hasChanged.set(true)
    }

    override suspend fun update() = mutex.withLock {
        back.copy(pending)
        hasChanged.set(true)
    }

    override fun release() {
        active.clear()
        pending.clear()
        back.clear()
    }

}