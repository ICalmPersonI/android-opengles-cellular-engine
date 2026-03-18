package com.calmperson.simulation.impl.statistics

import com.calmperson.simulation.api.statistics.SimulationStatisticsData

internal data class SimulationStatisticsDataImpl(
    override val genNumber: Int,
    override val lastGenDuration: Int,
    override val averageGenDuration: Float,
    override val generationsPerSecond: Int
) : SimulationStatisticsData {
}