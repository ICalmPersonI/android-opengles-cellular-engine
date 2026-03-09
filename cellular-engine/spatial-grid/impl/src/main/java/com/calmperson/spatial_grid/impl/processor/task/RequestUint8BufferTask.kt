package com.calmperson.spatial_grid.impl.processor.task

import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.fence.Fence
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTask
import com.calmperson.api.gl.gl_object.texture.TextureReadBuffer
import com.calmperson.spatial_grid.api.SpatialGrid
import com.calmperson.spatial_grid.impl.instance.SpatialGridImpl
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import com.calmperson.uint8_buffer.api.Uint8Buffer
import java.util.UUID

internal class RequestUint8BufferTask<T>(
    id: UUID,

    private val spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, SpatialGridImpl>,
    private val spatialGridReadBuffer: TextureReadBuffer,
    private val result: suspend (Uint8Buffer) -> T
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
        spatialGridReadBuffer.bind()
        spatialGridReadBuffer.read()

        fence?.destroy()
        fence = fenceFactory.invoke()
        spatialGridReadBuffer.unbind()
    }

    override suspend fun onEnd() {
        super.onEnd()

        spatialGridReadBuffer.bind()

        val buffer = spatialGridReadBuffer.map()
        result.invoke(buffer)

        spatialGridReadBuffer.unmap()
        spatialGridReadBuffer.unbind()
        buffer.dispose()
    }

    override fun destroy() {
        fence?.destroy()
    }

}