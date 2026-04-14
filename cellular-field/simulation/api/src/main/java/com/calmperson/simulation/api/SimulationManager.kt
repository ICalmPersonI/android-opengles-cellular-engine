package com.calmperson.simulation.api

import com.calmperson.rule.Rule
import com.calmperson.spatial_grid.api.InitialContent
import kotlinx.coroutines.flow.Flow
import java.io.File

interface SimulationManager {

    suspend fun create(name: String, width: Int, height: Int, rule: Rule, initialContent: InitialContent, initPosition: Pair<Int, Int>): Long
    suspend fun get(id: Long): Simulation?
    fun getAll(): Flow<List<Simulation>>

    suspend fun updateStatistic(id: Long, genDuration: Int, spatialGridBuffer: ByteArray?)
    suspend fun remove(id: Long)
    suspend fun save(id: Long, dir: File)
    suspend fun load(id: Long, dir: File)
    suspend fun saveAll(dir: File)
}