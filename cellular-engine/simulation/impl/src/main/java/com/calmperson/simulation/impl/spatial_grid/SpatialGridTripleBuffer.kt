package com.calmperson.simulation.impl.spatial_grid

import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.sync.withLock

internal class SpatialGridTripleBuffer(
    private val glContextExecutor: OffRenderGlContextExecutor,
    factory: () -> SpatialGridImpl
) : ThreadSafeTripleBuffer<SpatialGrid, SpatialGridImpl>() {

    override var active: SpatialGridImpl = factory.invoke()
    override var pending: SpatialGridImpl = factory.invoke()
    override val back: SpatialGridImpl = factory.invoke()

    override suspend fun update() = mutex.withLock {
        back.swap(pending)
        hasChanged.set(true)
    }

    override fun dispose() {
        glContextExecutor.runBlocking {
            active.dispose()
            pending.dispose()
            back.dispose()
        }
    }

}