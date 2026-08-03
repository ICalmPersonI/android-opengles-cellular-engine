package com.calmperson.simulation.impl.statistics

import com.calmperson.simulation.api.statistics.SimulationStatistics
import com.calmperson.simulation.api.statistics.SimulationStatisticsManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap

class SimulationStatisticsManagerImpl : SimulationStatisticsManager {

    private val statistics = ConcurrentHashMap<Long, MutableStateFlow<SimulationStatisticsImpl?>>()

    override suspend fun create(id: Long) {
        val newStats = SimulationStatisticsImpl(id)

        statistics.getOrPut(id) { MutableStateFlow(null) }.value = newStats
    }

    override fun getAsFlow(id: Long): Flow<SimulationStatistics?> {
        return statistics.getOrPut(id) { MutableStateFlow(null) }.asStateFlow()
    }

    override suspend fun get(id: Long): SimulationStatistics {
        return statistics.getOrPut(id) { MutableStateFlow(null) }.value ?: throw IllegalStateException()
    }

    override suspend fun getAll(): List<SimulationStatistics> = statistics.values.mapNotNull { it.value }

    override suspend fun remove(id: Long) {
        statistics[id]?.value = null

        statistics.remove(id)
    }
}
