package com.calmperson.simulation_runtime_controller.api.statistics

import kotlinx.coroutines.flow.SharedFlow

interface SimulationStatistics {
    val genNumber: Int
    val averageGenDuration: Float
    val lastGenDuration: Int
    val generationsPerSecond: Int

    val flow: SharedFlow<SimulationStatisticsData>
}