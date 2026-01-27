package com.calmperson.simulation.impl.processor.task

import com.calmperson.api.gl.fence.Fence
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.impl.spatial_grid.MutableSpatialGrid
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import java.util.UUID

class ComputeTask<T : MutableSpatialGrid>(
    override val id: UUID,
    override var fence: Fence? = null,
    val spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
    val shaderProgram: ShaderProgram,
    val tileSize: Int,
    var start: Long,
) : SimulationProcessorTask {

    public override suspend fun destroy() {
        shaderProgram.destroy()
        fence?.destroy()
    }
}