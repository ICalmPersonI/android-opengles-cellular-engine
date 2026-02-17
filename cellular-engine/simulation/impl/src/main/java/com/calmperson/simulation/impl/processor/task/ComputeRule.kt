package com.calmperson.simulation.impl.processor.task

import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.fence.Fence
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.geomenty.FullscreenQuad
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorRepeatableTask
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.simulation.impl.spatial_grid.MutableSpatialGrid
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.statistic_broadcast.SimulationStatisticBroadcast
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import java.lang.Integer.min
import java.util.UUID

internal class ComputeRule<T : MutableSpatialGrid>(
    id: UUID,

    private val shaderProgram: ShaderProgram,
    private val tileSize: Int,

    private val spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
    private val statisticBroadcast: SimulationStatisticBroadcast,
) : OffRenderProcessorRepeatableTask(id) {

    private companion object {
        private const val U_VALUES = "u_values"
    }

    override suspend fun begin(
        fbo: FrameBufferObject,
        fullscreenQuad: FullscreenQuad,
        gl3: Gl3,
        fenceFactory: () -> Fence
    ) {
        startTimestamp = System.currentTimeMillis()

        val front = spatialGridTripleBuffer.getCurrentReadBuffer()
        val back = spatialGridTripleBuffer.back

        val width = front.width
        val height = front.height

        back.bind()
        back.attach(fbo)

        front.bind()
        shaderProgram.bind()
        shaderProgram.setUniform1i(U_VALUES, 0)

        val tileSize = tileSize
        val tilesWidth = (width + tileSize - 1) / tileSize
        val tilesHeight = (height + tileSize - 1) / tileSize
        for (tileX in 0 until tilesWidth) {
            for (tileY in 0 until tilesHeight) {
                val x = tileX * tileSize
                val y = tileY * tileSize
                val tileWidth = min(tileSize, width - x)
                val tileHeight = min(tileSize, height - y)

                gl3.glViewport(
                    x.toFloat(), y.toFloat(),
                    tileWidth.toFloat(), tileHeight.toFloat()
                )
                fullscreenQuad.draw()
            }
        }

        fence?.destroy()
        fence = fenceFactory.invoke()
    }

    override suspend fun onEnd() {
        super.onEnd()
        spatialGridTripleBuffer.update()
        startTimestamp?.let { timestamp ->
            val genDuration = System.currentTimeMillis() - timestamp
            statisticBroadcast.update(genDuration.toInt())
        }
    }

    override suspend fun destroy() {
        shaderProgram.destroy()
        fence?.destroy()
    }
}