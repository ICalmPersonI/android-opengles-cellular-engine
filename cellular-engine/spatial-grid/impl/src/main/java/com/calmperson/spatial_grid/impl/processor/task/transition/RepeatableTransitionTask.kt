package com.calmperson.spatial_grid.impl.processor.task.transition

import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorRepeatableTask
import com.calmperson.api.gl.gl_object.shader_program.ShaderProgram
import com.calmperson.spatial_grid.api.tile.TileArray
import com.calmperson.spatial_grid.impl.context.grid.SpatialGridDoubleBuffer
import com.calmperson.spatial_grid.impl.context.grid.SpatialGridTripleBufferView
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class RepeatableTransitionTask(
    id: Uuid,

    private val shaderProgram: ShaderProgram,
    private val size: TileArray,

    private val spatialGridTripleBufferView: SpatialGridTripleBufferView,
    private val spatialGridDoubleBuffer: SpatialGridDoubleBuffer,
    private val afterEnd: (Int) -> Unit
) : OffRenderProcessorRepeatableTask(id) {

    private companion object {
        private const val U_VALUES = "u_values"
        private const val U_FRAME = "u_frame"
        private const val U_SIZE_MASK = "u_sizeMask"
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
        shaderProgram.bind()
        shaderProgram.setUniform2i(U_SIZE_MASK, width - 1, height - 1)
        shaderProgram.setUniform1iOptional(U_VALUES, 0)
        shaderProgram.setUniform1uiOptional(U_FRAME, TransitionTaskFrameCounter.frame)

        val tileSize = size.tileSize
        val tilesWidth = (width + tileSize - 1) / tileSize
        val tilesHeight = (height + tileSize - 1) / tileSize
        for (tileX in 0 until tilesWidth) {
            for (tileY in 0 until tilesHeight) {
                val x = tileX * tileSize
                val y = tileY * tileSize
                val tileWidth = Integer.min(tileSize, width - x)
                val tileHeight = Integer.min(tileSize, height - y)

                gl3.glViewport(
                    x.toFloat(), y.toFloat(),
                    tileWidth.toFloat(), tileHeight.toFloat()
                )
                fullscreenQuad.draw()
            }
        }

        fbo.detachTexture(0)
        fbo.detachTexture(1)
        fbo.setActiveTextureAttachments(1)
    }

    override fun onEnd() {
        TransitionTaskFrameCounter.increase()

        spatialGridDoubleBuffer.swap()
        spatialGridTripleBufferView.updatePendingBuffer()

        val computeDuration = System.currentTimeMillis() - startTimestamp
        afterEnd.invoke(computeDuration.toInt())
    }

    override fun release() {
        shaderProgram.destroy()
    }
}