package com.calmperson.spatial_grid.impl.processor.task

import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTask
import com.calmperson.spatial_grid.impl.instance.grid.SpatialGridDoubleBuffer
import com.calmperson.spatial_grid.impl.instance.grid.SpatialGridDoubleBufferView
import com.calmperson.spatial_grid.impl.instance.input_buffer.SpatialGridInputBufferImpl
import java.util.UUID

internal class ApplyInputBufferTask(
    id: UUID,

    private val spatialGridDoubleBufferView: SpatialGridDoubleBufferView,
    private val spatialGridDoubleBuffer: SpatialGridDoubleBuffer,
    private val inputBuffer: SpatialGridInputBufferImpl
) : OffRenderProcessorTask(id) {

    override suspend fun begin(
        fbo: FrameBufferObject,
        fullscreenQuad: FullscreenQuad,
        gl3: Gl3
    ) {
        spatialGridDoubleBuffer.swap()

        val write = spatialGridDoubleBuffer.getWriteBuffer()
        spatialGridDoubleBufferView.lockBackBuffer()
        val back = spatialGridDoubleBufferView.getBackBuffer()

        inputBuffer.apply(write)

        write.bind()
        write.attach(fbo)

        back.bind()
        fbo.copy(0, 0, 0, 0, back.width, back.height)
    }

    override suspend fun onEnd() {
        spatialGridDoubleBuffer.swap()
        spatialGridDoubleBufferView.unlockBackBuffer()
    }

    override fun release() {
    }

}