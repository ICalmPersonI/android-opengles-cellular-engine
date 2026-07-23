package com.calmperson.simulation.impl.statistics

import com.calmperson.simulation.api.statistics.SimulationStatistics
import com.calmperson.simulation.api.statistics.SimulationStatisticsManager
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap

class SimulationStatisticsManagerImpl : SimulationStatisticsManager {

    private val data = Long2ObjectOpenHashMap<SimulationStatisticsImpl>()

    override suspend fun create(id: Long) {
        data.put(id, SimulationStatisticsImpl(id))
    }

    override suspend fun get(id: Long): SimulationStatistics = data.get(id)
    override suspend fun getAll(): List<SimulationStatistics> = data.values.toList()

    override suspend fun remove(id: Long) {
        data.remove(id)
    }

}