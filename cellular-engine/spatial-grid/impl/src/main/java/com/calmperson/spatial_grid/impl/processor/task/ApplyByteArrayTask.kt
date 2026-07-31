package com.calmperson.spatial_grid.impl.processor.task

import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTask
import com.calmperson.api.gl.gl_object.texture.TextureWriteBuffer
import com.calmperson.spatial_grid.impl.instance.grid.SpatialGridDoubleBuffer
import com.calmperson.spatial_grid.impl.instance.grid.SpatialGridDoubleBufferView
import java.util.UUID

internal class ApplyByteArrayTask(
    id: UUID,

    private val spatialGridDoubleBufferView: SpatialGridDoubleBufferView,
    private val spatialGridDoubleBuffer: SpatialGridDoubleBuffer,
    private val spatialGridWriteBuffer: TextureWriteBuffer,
    private val byteArray: ByteArray,
    private val onEnd: (suspend () -> Unit)? = null
) : OffRenderProcessorTask(id) {

    override suspend fun begin(
        fbo: FrameBufferObject,
        fullscreenQuad: FullscreenQuad,
        gl3: Gl3
    ) {
        val write = spatialGridDoubleBuffer.getWriteBuffer()
        spatialGridDoubleBufferView.lockBackBuffer()
        val back = spatialGridDoubleBufferView.getBackBuffer()

        spatialGridWriteBuffer.bind()
        spatialGridWriteBuffer.map(byteArray)
        spatialGridWriteBuffer.unmap()
        write.bind()
        spatialGridWriteBuffer.write()
        back.bind()
        spatialGridWriteBuffer.write()

        spatialGridWriteBuffer.unbind()
    }

    override suspend fun onEnd() {
        spatialGridDoubleBuffer.swap()
        spatialGridDoubleBufferView.unlockBackBuffer()
        onEnd?.invoke()
    }

    override fun release() {
    }

}