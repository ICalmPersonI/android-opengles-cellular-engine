package com.calmperson.simulation.impl.processor

import com.calmperson.api.gl.fence.Fence
import java.util.UUID

public interface SimulationProcessorTask {

    val id: UUID
    var fence: Fence?

    public suspend fun destroy()
}
