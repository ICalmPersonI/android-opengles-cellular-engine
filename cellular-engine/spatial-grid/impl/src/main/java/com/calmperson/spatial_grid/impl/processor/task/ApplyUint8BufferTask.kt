package com.calmperson.spatial_grid.impl.processor.task

import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.fence.Fence
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTask
import com.calmperson.api.gl.gl_object.texture.TextureWriteBuffer
import com.calmperson.spatial_grid.api.SpatialGrid
import com.calmperson.spatial_grid.impl.instance.SpatialGridImpl
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import com.calmperson.uint8_buffer.api.Uint8Buffer
import java.util.UUID

internal class ApplyUint8BufferTask(
    id: UUID,

    private val spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, SpatialGridImpl>,
    private val spatialGridWriteBuffer: TextureWriteBuffer,
    private val buffer: Uint8Buffer
) : OffRenderProcessorTask(id) {

    override suspend fun begin(
        fbo: FrameBufferObject,
        fullscreenQuad: FullscreenQuad,
        gl3: Gl3,
        fenceFactory: () -> Fence
    ) {
        val back = spatialGridTripleBuffer.back

        back.bind()
        spatialGridWriteBuffer.bind()
        spatialGridWriteBuffer.map(buffer)
        spatialGridWriteBuffer.unmap()
        spatialGridWriteBuffer.write()

        fence?.destroy()
        fence = fenceFactory.invoke()
        spatialGridWriteBuffer.unbind()
    }

    override suspend fun onEnd() {
        super.onEnd()
        buffer.destroy()
        spatialGridTripleBuffer.update()
    }

    override fun destroy() {
        fence?.destroy()
    }

}