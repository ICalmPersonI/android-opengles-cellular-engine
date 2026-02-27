package com.calmperson.simulation.impl.statistics

import com.calmperson.simulation.api.simulation.statistics.SimulationStatisticsBroadcast
import com.calmperson.uint8_buffer.api.Uint8Buffer

interface SimulationStatistics {
    val broadcast: SimulationStatisticsBroadcast
    fun update(genDuration: Int, uint8Buffer: Uint8Buffer? = null)
    fun serialize(): ByteArray
    fun deserialize(bytes: ByteArray)
}