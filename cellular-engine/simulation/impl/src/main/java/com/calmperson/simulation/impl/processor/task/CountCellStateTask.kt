package com.calmperson.simulation.impl.processor.task

import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.fence.Fence
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.geomenty.FullscreenQuad
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTask
import com.calmperson.api.gl.texture.TextureReadBuffer
import com.calmperson.simulation.impl.spatial_grid.MutableSpatialGrid
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.statistic_broadcast.SimulationStatisticBroadcast
import com.calmperson.simulation.impl.cell_state.CellStateRegistryImpl
import com.calmperson.simulation.native_ops.api.CellStateCounter
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import java.util.UUID

internal class CountCellStateTask<T : MutableSpatialGrid> (
    id: UUID,

    val spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
    val textureReadBuffer: TextureReadBuffer,
    val statisticBroadcast: SimulationStatisticBroadcast,
    val cellStateCounter: CellStateCounter
) : OffRenderProcessorTask(id) {

    override suspend fun begin(
        fbo: FrameBufferObject,
        fullscreenQuad: FullscreenQuad,
        gl3: Gl3,
        fenceFactory: () -> Fence
    ) {
        val active = spatialGridTripleBuffer.getActiveBuffer()

        active.bind()
        active.attach(fbo)
        textureReadBuffer.bind()
        textureReadBuffer.read()

        fence?.destroy()
        fence = fenceFactory.invoke()
        textureReadBuffer.unbind()
    }

    override suspend fun onEnd() {
        super.onEnd()
        textureReadBuffer.bind()
        val buffer = textureReadBuffer.map()
        val count = cellStateCounter.count(
            readBufferData = buffer,
            textureWidth = spatialGridTripleBuffer.back.width,
            textureHeight = spatialGridTripleBuffer.back.height,
            cellStateNumber = CellStateRegistryImpl.CELL_STATES_NUMBER
        )
        textureReadBuffer.unmap()
        textureReadBuffer.unbind()
        buffer.destroy()

        statisticBroadcast.update(0, count)
    }

    override suspend fun destroy() {
        textureReadBuffer.destroy()
        fence?.destroy()
    }

}