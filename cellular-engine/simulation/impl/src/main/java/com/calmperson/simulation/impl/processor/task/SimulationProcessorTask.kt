package com.calmperson.simulation.impl.processor.task

import com.calmperson.api.gl.fence.Fence
import java.util.UUID

public interface SimulationProcessorTask {

    val id: UUID
    var fence: Fence?

    public suspend fun solve()
    public suspend fun destroy()
}