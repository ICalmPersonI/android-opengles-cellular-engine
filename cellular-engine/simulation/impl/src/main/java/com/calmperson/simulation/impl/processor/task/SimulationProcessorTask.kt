package com.calmperson.simulation.impl.processor.task

import com.calmperson.api.gl.fence.Fence
import java.util.UUID

internal interface SimulationProcessorTask {

    val id: UUID
    var fence: Fence?

    suspend fun solve()
    suspend fun destroy()
}