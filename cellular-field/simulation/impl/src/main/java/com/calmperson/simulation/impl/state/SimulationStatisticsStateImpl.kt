package com.calmperson.simulation.impl.state

import com.calmperson.simulation.api.state.SimulationStatisticsState
import kotlinx.serialization.Serializable

@Serializable
data class SimulationStatisticsStateImpl(
    override val id: Long,
    override val genNumber: Int,
    override val lastGenDuration: Int,
    override val averageGenDuration: Float
) : SimulationStatisticsState