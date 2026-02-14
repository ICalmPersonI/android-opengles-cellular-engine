package com.calmperson.simulation.impl.processor.task

import com.calmperson.api.gl.fence.Fence

internal interface SimulationProcessorTask {

    val id: Long
    var fence: Fence?

    suspend fun solve()
    suspend fun destroy()
}