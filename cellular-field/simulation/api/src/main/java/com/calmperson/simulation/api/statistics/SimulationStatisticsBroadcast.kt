package com.calmperson.simulation.api.statistics

import kotlinx.coroutines.flow.SharedFlow


interface SimulationStatisticsBroadcast {
    val flow: SharedFlow<SimulationStatisticsData>
}