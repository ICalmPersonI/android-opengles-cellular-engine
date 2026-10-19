package com.calmperson.simulation_runtime_controller.impl.statistics

import com.calmperson.simulation_runtime_controller.api.statistics.SimulationStatisticsData

internal data class SimulationStatisticsDataImpl(
    override val genNumber: Int,
    override val lastGenDuration: Int,
    override val averageGenDuration: Float,
    override val generationsPerSecond: Int
) : SimulationStatisticsData