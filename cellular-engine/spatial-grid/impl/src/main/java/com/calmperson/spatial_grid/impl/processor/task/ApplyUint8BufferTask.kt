package com.calmperson.spatial_grid.impl.processor.task

import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTask
import com.calmperson.api.gl.gl_object.texture.TextureWriteBuffer
import com.calmperson.spatial_grid.impl.instance.grid.SpatialGridDoubleBuffer
import com.calmperson.spatial_grid.impl.instance.grid.SpatialGridDoubleBufferView
import com.calmperson.uint8_buffer.api.Uint8Buffer
import java.util.UUID

internal class ApplyUint8BufferTask(
    id: UUID,

    private val spatialGridDoubleBufferView: SpatialGridDoubleBufferView,
    private val spatialGridDoubleBuffer: SpatialGridDoubleBuffer,
    private val spatialGridWriteBuffer: TextureWriteBuffer,
    private val buffer: Uint8Buffer
) : OffRenderProcessorTask(id) {

    override suspend fun begin(
        fbo: FrameBufferObject,
        fullscreenQuad: FullscreenQuad,
        gl3: Gl3
    ) {
        val write = spatialGridDoubleBuffer.getWriteBuffer()
        spatialGridDoubleBufferView.lockBackBuffer()
        val back = spatialGridDoubleBufferView.getBackBuffer()

        write.bind()
        spatialGridWriteBuffer.bind()
        spatialGridWriteBuffer.map(buffer)
        spatialGridWriteBuffer.unmap()
        write.bind()
        spatialGridWriteBuffer.write()
        back.bind()
        spatialGridWriteBuffer.write()

        spatialGridWriteBuffer.unbind()
    }

    override suspend fun onEnd() {
        buffer.destroy()
        spatialGridDoubleBuffer.swap()
        spatialGridDoubleBufferView.unlockBackBuffer()
    }

    override fun release() { }

}