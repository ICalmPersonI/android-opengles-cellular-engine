package com.calmperson.simulation.impl

import android.util.Log
import com.calmperson.rule.Rule
import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.api.SimulationManager
import com.calmperson.simulation.impl.long_id.LongId
import com.calmperson.simulation.impl.statistics.SimulationStatisticsBroadcastImpl
import com.calmperson.simulation.impl.statistics.SimulationStatisticsImpl
import com.calmperson.spatial_grid.api.InitialContent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.File
import java.util.concurrent.ConcurrentHashMap


internal class SimulationManagerImpl : SimulationManager {


    private companion object {
        private val TAG = SimulationManagerImpl::class.simpleName
    }

    private val lookup = ConcurrentHashMap<Long, SimulationImpl>()
    private val aliveSimulation = MutableStateFlow<List<SimulationImpl>>(emptyList())

    override suspend fun create(name: String, width: Int, height: Int, rule: Rule, initialContent: InitialContent, initPosition: Pair<Int, Int>): Long {
        val id = LongId.generateId()
        Log.e(TAG, id.toString())

        val simulation = SimulationImpl(
            id = id,
            name = name,
            width = width,
            height = height,
            statisticsBroadcast = SimulationStatisticsBroadcastImpl(),
            statistics = SimulationStatisticsImpl(),
            initFieldContent = initialContent,
            initPositions = initPosition,
            _rule = rule
        )

        lookup[id] = simulation
        aliveSimulation.emit(aliveSimulation.value + simulation)

        return id
    }

    override suspend fun get(id: Long): Simulation? {
        return lookup.get(id)
    }

    override fun getAll(): Flow<List<Simulation>> = aliveSimulation

    override suspend fun updateStatistic(id: Long, genDuration: Int, spatialGridBuffer: ByteArray?) {
        lookup.get(id)?.let {
            it.statistics.update(genDuration, spatialGridBuffer)
            it.statisticsBroadcast.update(it.statistics)
        }
    }

    override suspend fun remove(id: Long) {
        lookup.remove(id)
    }

    override suspend fun save(id: Long, dir: File) {
    }

    override suspend fun load(id: Long, dir: File) {
    }

    override suspend fun saveAll(dir: File) {

    }

}
