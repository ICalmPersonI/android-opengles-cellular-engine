package com.calmperson.spatial_grid.impl.task.io.write

import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.gl_object.shader_program.ShaderProgram
import com.calmperson.api.gl.gl_object.texture.TextureWriteBuffer
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTask
import com.calmperson.spatial_grid.api.tile.TileArray
import com.calmperson.spatial_grid.impl.context.grid.SpatialGridDoubleBuffer
import com.calmperson.spatial_grid.impl.context.grid.SpatialGridTripleBufferView
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class WriteRequest(
    id: Uuid,

    private val tiles: List<WriteTileData>,
    private val bufferSize: Int,

    private val copyShader: ShaderProgram,
    private val size: TileArray,

    private val spatialGridTripleBufferView: SpatialGridTripleBufferView,
    private val spatialGridDoubleBuffer: SpatialGridDoubleBuffer,
    private val spatialGridWriteBuffer: TextureWriteBuffer,

    private val onEnd: (() -> Unit)? = null
) : OffRenderProcessorTask(id) {

    private companion object {
        private const val U_GRID_STATE = "u_gridState"
    }

    override fun begin(
        fbo: FrameBufferObject,
        fullscreenQuad: FullscreenQuad,
        gl3: Gl3
    ) {
        val read = spatialGridDoubleBuffer.getReadBuffer()
        val write = spatialGridDoubleBuffer.getWriteBuffer()

        val back = spatialGridTripleBufferView.getBackBuffer()

        val width = size.length
        val height = size.length

        write.bind()
        write.attach(fbo, 0)
        back.bind()
        back.attach(fbo, 1)
        fbo.setActiveTextureAttachments(2)

        read.bind()
        copyShader.bind()
        copyShader.setUniform1iOptional(U_GRID_STATE, 0)

        gl3.glViewport(0f, 0f, width.toFloat(), height.toFloat())
        fullscreenQuad.draw()

        fbo.detachTexture(0)
        fbo.detachTexture(1)
        fbo.setActiveTextureAttachments(1)



        spatialGridWriteBuffer.bind()
        spatialGridWriteBuffer.map(bufferSize)
        
        var i = 0
        while (i < tiles.size) {
            val (_, _, _, _, tile) = tiles[i]
            val size = tile.size
            val offset = i * size
            spatialGridWriteBuffer.append(offset, size, tile)
            i++
        }

        spatialGridWriteBuffer.unmap()

        write.bind()
        i = 0
        while (i < tiles.size) {
            val (x, y, width, height, tile) = tiles[i]
            val size = tile.size
            val offset = i * size
            spatialGridWriteBuffer.write(x, y, width, height, offset)
            i++
        }

        back.bind()
        i = 0
        while (i < tiles.size) {
            val (x, y, width, height, tile) = tiles[i]
            val size = tile.size
            val offset = i * size
            spatialGridWriteBuffer.write(x, y, width, height, offset)
            i++
        }

        spatialGridWriteBuffer.unbind()
    }

    override fun onEnd() {
        spatialGridDoubleBuffer.swap()
        spatialGridTripleBufferView.updatePendingBuffer()
        onEnd?.invoke()
    }

    override fun release() {
        copyShader.destroy()
    }

}