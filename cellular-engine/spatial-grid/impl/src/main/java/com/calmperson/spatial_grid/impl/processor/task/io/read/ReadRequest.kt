package com.calmperson.spatial_grid.impl.processor.task.io.read

import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.gl_object.texture.TextureReadBuffer
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTask
import com.calmperson.spatial_grid.impl.context.grid.SpatialGridDoubleBuffer
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class ReadRequest(
    id: Uuid,

    private val tiles: List<ReadTileData>,
    private val bufferSize: Int,

    private val spatialGridDoubleBuffer: SpatialGridDoubleBuffer,
    private val spatialGridReadBuffer: TextureReadBuffer,

    private val onEndResult: (List<ByteArray>) -> Unit
) : OffRenderProcessorTask(id) {

    override fun begin(
        fbo: FrameBufferObject,
        fullscreenQuad: FullscreenQuad,
        gl3: Gl3
    ) {
        val read = spatialGridDoubleBuffer.getReadBuffer()

        read.bind()
        read.attach(fbo, 0)
        spatialGridReadBuffer.bind()

        var i = 0
        while (i < tiles.size) {
            val (x, y, width, height) = tiles[i]
            val size = width * height
            spatialGridReadBuffer.append(x, y, width, height, i * size)
            i++
        }

        spatialGridReadBuffer.unbind()
        fbo.detachTexture(0)
    }

    override fun onEnd() {
        spatialGridReadBuffer.bind()
        spatialGridReadBuffer.map(bufferSize)

        val result = mutableListOf<ByteArray>()
        var i = 0
        while (i < tiles.size) {
            val (_, _, width, height) = tiles[i]
            val size = width * height
            val offset = i * size
            result.add(spatialGridReadBuffer.read(offset, size))
            i++
        }

        spatialGridReadBuffer.unmap()
        spatialGridReadBuffer.unbind()

        onEndResult.invoke(result)
    }

    override fun release() { }

}