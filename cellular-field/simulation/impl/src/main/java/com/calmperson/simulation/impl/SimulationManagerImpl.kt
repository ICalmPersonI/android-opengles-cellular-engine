package com.calmperson.simulation.impl

import com.calmperson.rule.Rule
import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.api.SimulationManager
import com.calmperson.simulation.impl.long_id.LongId
import com.calmperson.simulation.impl.statistics.SimulationStatisticsBroadcastImpl
import com.calmperson.simulation.impl.statistics.SimulationStatisticsImpl
import java.io.File
import java.util.concurrent.ConcurrentHashMap


internal class SimulationManagerImpl : SimulationManager {


    private companion object {
        private val TAG = SimulationManagerImpl::class.simpleName
    }

    private val aliveSimulations = ConcurrentHashMap<Long, SimulationImpl>()

    override suspend fun create(rule: Rule): Long {
        val id = LongId.generateId()

        val simulation = SimulationImpl(
            id = id,
            statisticsBroadcast = SimulationStatisticsBroadcastImpl(),
            statistics = SimulationStatisticsImpl(),
            _rule = rule
        )

        aliveSimulations[id] = simulation

        return id
    }

    override suspend fun get(id: Long): Simulation? {
        return aliveSimulations.get(id)
    }

    override suspend fun updateStatistic(id: Long, genDuration: Int, spatialGridBuffer: ByteArray?) {
        aliveSimulations.get(id)?.let {
            it.statistics.update(genDuration, spatialGridBuffer)
            it.statisticsBroadcast.update(it.statistics)
        }
    }

    override suspend fun remove(id: Long) {
        aliveSimulations.remove(id)
    }

    override suspend fun save(id: Long, dir: File) {
    }

    override suspend fun load(id: Long, dir: File) {
    }

    override suspend fun saveAll(dir: File) {

    }

}
