package com.calmperson.simulation.api.statistics

import kotlinx.coroutines.flow.SharedFlow

interface SimulationStatistics {
    val id: Long
    val genNumber: Int
    val averageGenDuration: Float
    val lastGenDuration: Int
    val generationsPerSecond: Int

    val flow: SharedFlow<SimulationStatisticsData>
}