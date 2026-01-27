package com.calmperson.simulation.impl.processor.task

import com.calmperson.api.gl.fence.Fence
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.simulation.api.simulation.input_buffer.SimulationInputBuffer
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.impl.spatial_grid.MutableSpatialGrid
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import java.util.UUID

class ApplyInputBufferTask<T : MutableSpatialGrid> (
    override val id: UUID,
    override var fence: Fence? = null,
    val spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
    val inputBuffer: SimulationInputBuffer,
    val shaderProgram: ShaderProgram
) : SimulationProcessorTask {

    override suspend fun destroy() {
        fence?.destroy()
    }
}