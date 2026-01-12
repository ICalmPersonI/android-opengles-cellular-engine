package com.calmperson.impl.core.simulation.processor

import com.calmperson.api.core.simulation.Simulation
import com.calmperson.api.gl.fence.Fence

public data class SimulationProcessorTask(
    val simulation: Simulation,
    var fence: Fence
) {
}
