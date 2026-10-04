package com.calmperson.spatial_grid.impl.processor.task

import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTask
import com.calmperson.api.gl.gl_object.texture.TextureWriteBuffer
import com.calmperson.spatial_grid.impl.context.grid.SpatialGridDoubleBuffer
import com.calmperson.spatial_grid.impl.context.grid.SpatialGridTripleBufferView
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
@OptIn(ExperimentalUuidApi::class)
internal class ApplyByteArrayTask(
    id: Uuid,

    private val spatialGridTripleBufferView: SpatialGridTripleBufferView,
    private val spatialGridDoubleBuffer: SpatialGridDoubleBuffer,
    private val spatialGridWriteBuffer: TextureWriteBuffer,
    private val byteArray: ByteArray,
    private val onEnd: (() -> Unit)? = null
) : OffRenderProcessorTask(id) {

    override fun begin(
        fbo: FrameBufferObject,
        fullscreenQuad: FullscreenQuad,
        gl3: Gl3
    ) {
        val write = spatialGridDoubleBuffer.getWriteBuffer()
        val back = spatialGridTripleBufferView.getBackBuffer()

        spatialGridWriteBuffer.bind()
        spatialGridWriteBuffer.map(byteArray)
        spatialGridWriteBuffer.unmap()
        write.bind()
        spatialGridWriteBuffer.write()
        back.bind()
        spatialGridWriteBuffer.write()

        spatialGridWriteBuffer.unbind()
    }

    override fun onEnd() {
        spatialGridDoubleBuffer.swap()
        spatialGridTripleBufferView.updatePendingBuffer()
        onEnd?.invoke()
    }

    override fun release() {
    }

}