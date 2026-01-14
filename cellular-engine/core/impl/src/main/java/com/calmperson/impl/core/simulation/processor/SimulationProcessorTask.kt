package com.calmperson.impl.core.simulation.processor

import com.calmperson.api.core.simulation.Simulation
import com.calmperson.api.gl.fence.Fence
import com.calmperson.api.gl.shader_program.ShaderProgram

public data class SimulationProcessorTask(
    var start: Long,
    val simulation: Simulation,
    val shaderProgram: ShaderProgram,
    var fence: Fence? = null
) {

    public suspend fun destroy() {
        shaderProgram.destroy()
        fence?.destroy()
    }
}
