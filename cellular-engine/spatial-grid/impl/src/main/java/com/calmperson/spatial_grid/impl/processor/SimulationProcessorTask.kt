package com.calmperson.spatial_grid.impl.processor

import com.calmperson.api.gl.fence.Fence
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.spatial_grid.impl.grid.SpatialGridTripleBuffer
import java.util.UUID

public data class SimulationProcessorTask(
    val id: UUID,
    val tripleBuffer: SpatialGridTripleBuffer,
    val shaderProgram: ShaderProgram,
    val tileSize: Int,
    var fence: Fence? = null,
    var start: Long,
) {

    public suspend fun destroy() {
        shaderProgram.destroy()
        fence?.destroy()
    }
}
