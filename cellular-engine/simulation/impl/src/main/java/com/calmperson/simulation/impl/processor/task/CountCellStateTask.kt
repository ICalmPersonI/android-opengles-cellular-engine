package com.calmperson.simulation.impl.processor.task

import com.calmperson.api.gl.fence.Fence
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.texture.TextureReadBuffer
import com.calmperson.simulation.impl.spatial_grid.MutableSpatialGrid
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.statistic_broadcast.SimulationStatisticBroadcast
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import java.util.UUID

internal class CountCellStateTask<T : MutableSpatialGrid>(
    override val id: UUID,
    override var fence: Fence? = null,
    val spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
    val statisticBroadcast: SimulationStatisticBroadcast,
    val fbo: FrameBufferObject,
    val textureReadBuffer: TextureReadBuffer,
    val fenceFactory: () -> (Fence)
) : SimulationProcessorTask {

    override suspend fun solve() {
        val active = spatialGridTripleBuffer.getActiveBuffer()

        active.bind()
        active.attach(fbo)
        textureReadBuffer.bind()
        textureReadBuffer.read()

        fence?.destroy()
        fence = fenceFactory.invoke()
        textureReadBuffer.unbind()
    }

    override suspend fun destroy() {
        textureReadBuffer.destroy()
        fence?.destroy()
    }

}