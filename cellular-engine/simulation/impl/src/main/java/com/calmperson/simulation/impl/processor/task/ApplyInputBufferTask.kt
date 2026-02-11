package com.calmperson.simulation.impl.processor.task

import com.calmperson.api.gl.fence.Fence
import com.calmperson.simulation.impl.spatial_grid.MutableSpatialGrid
import com.calmperson.simulation.api.spatial_grid.input_buffer.SpatialGridInputBuffer
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import java.util.UUID

internal class ApplyInputBufferTask<T : MutableSpatialGrid> (
    override val id: UUID,
    override var fence: Fence? = null,
    val spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
    val inputBuffer: SpatialGridInputBuffer,
    val fenceFactory: () -> (Fence)
) : SimulationProcessorTask {

    override suspend fun solve() {
        val back = spatialGridTripleBuffer.back

        back.bind()
        inputBuffer.apply(back)

        fence?.destroy()
        fence = fenceFactory.invoke()
    }

    override suspend fun destroy() {
        fence?.destroy()
    }
}