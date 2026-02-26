package com.calmperson.simulation.statistics.api

import com.calmperson.uint8_buffer.api.Uint8Buffer

interface SimulationStatistics {
    val broadcast: SimulationStatisticsBroadcast
    fun update(genDuration: Int, uint8Buffer: Uint8Buffer? = null)
    fun serialize(): ByteArray
    fun deserialize(bytes: ByteArray)
}