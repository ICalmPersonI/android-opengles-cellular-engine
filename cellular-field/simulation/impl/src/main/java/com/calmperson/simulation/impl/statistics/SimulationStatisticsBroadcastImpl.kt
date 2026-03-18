package com.calmperson.simulation.impl.statistics

import com.calmperson.simulation.api.statistics.SimulationStatisticsBroadcast
import com.calmperson.simulation.api.statistics.SimulationStatisticsData
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

internal class SimulationStatisticsBroadcastImpl : SimulationStatisticsBroadcast {

    private val sharedFlow = MutableSharedFlow<SimulationStatisticsDataImpl>(replay = 1)
    override val flow: SharedFlow<SimulationStatisticsData> = sharedFlow.asSharedFlow()

    init {
        sharedFlow.tryEmit(
            SimulationStatisticsDataImpl(
                genNumber = 0,
                lastGenDuration = 0,
                averageGenDuration = 0f,
                generationsPerSecond = 0
            )
        )
    }

    internal suspend fun update(statistics: SimulationStatistics) {
        sharedFlow.emit(
            SimulationStatisticsDataImpl(
                genNumber = statistics.genNumber,
                lastGenDuration = statistics.lastGenDuration,
                averageGenDuration = statistics.averageGenDuration,
                generationsPerSecond = statistics.generationsPerSecond
            )
        )
    }

}