package com.calmperson.simulation.impl.statistics

import com.calmperson.simulation.api.statistics.SimulationStatisticsBroadcast

interface SimulationStatistics {
    val broadcast: SimulationStatisticsBroadcast
    fun update(genDuration: Int)
    fun serialize(): ByteArray
    fun deserialize(bytes: ByteArray)
}