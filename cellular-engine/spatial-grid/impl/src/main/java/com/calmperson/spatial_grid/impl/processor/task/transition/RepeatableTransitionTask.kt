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

    private val transitionShader: ShaderProgram,
    private val size: TileArray,

    private val spatialGridTripleBufferView: SpatialGridTripleBufferView,
    private val spatialGridDoubleBuffer: SpatialGridDoubleBuffer,
    private val onEnd: (Int) -> Unit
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
        transitionShader.bind()
        transitionShader.setUniform2i(U_SIZE_MASK, width - 1, height - 1)
        transitionShader.setUniform1iOptional(U_VALUES, 0)
        transitionShader.setUniform1uiOptional(U_FRAME, TransitionTaskFrameCounter.frame)

        gl3.glViewport(0f, 0f, width.toFloat(), height.toFloat())
        fullscreenQuad.draw()

        fbo.detachTexture(0)
        fbo.detachTexture(1)
        fbo.setActiveTextureAttachments(1)
    }

    override fun onEnd() {
        TransitionTaskFrameCounter.increase()

        spatialGridDoubleBuffer.swap()
        spatialGridTripleBufferView.updatePendingBuffer()

        val computeDuration = System.currentTimeMillis() - startTimestamp
        onEnd.invoke(computeDuration.toInt())
    }

    override fun release() {
        transitionShader.destroy()
    }
}