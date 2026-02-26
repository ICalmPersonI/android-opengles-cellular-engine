package com.calmperson.simulation.statistics.impl

import com.calmperson.simulation.statistics.api.SimulationStatistics
import com.calmperson.simulation.statistics.api.SimulationStatisticsFactory

object SimulationStatisticsFactoryImpl : SimulationStatisticsFactory {

    override fun create(): SimulationStatistics {
        val broadcast = SimulationStatisticBroadcastImpl()
        return SimulationStatisticsImpl(broadcast)
    }

}