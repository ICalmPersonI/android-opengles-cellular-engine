package com.calmperson.simulation.impl.grid

import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.simulation.api.grid.SpatialGrid
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer

public class SpatialGridTripleBuffer(
    private val glContextExecutor: OffRenderGlContextExecutor,
    factory: () -> MutableSpatialGrid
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
        glContextExecutor.runBlocking {
            active.dispose()
            pending.dispose()
            back.dispose()
        }
    }

}