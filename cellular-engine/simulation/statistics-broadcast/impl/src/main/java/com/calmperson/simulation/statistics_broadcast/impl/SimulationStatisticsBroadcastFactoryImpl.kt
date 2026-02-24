package com.calmperson.simulation.statistics_broadcast.impl

import com.calmperson.simulation.statistics_broadcast.api.SimulationStatisticsBroadcast
import com.calmperson.simulation.statistics_broadcast.api.SimulationStatisticsBroadcastFactory

object SimulationStatisticsBroadcastFactoryImpl : SimulationStatisticsBroadcastFactory {
    override fun create(cellColorsNumber: Int): SimulationStatisticsBroadcast {
        return SimulationStatisticBroadcastImpl(cellColorsNumber)
    }
}