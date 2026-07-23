package com.calmperson.simulation.api.data

import com.calmperson.simulation.api.Simulation
import kotlinx.coroutines.flow.Flow

interface SimulationRepository {
    suspend fun put(simulation: Simulation)
    suspend fun get(id: Long): Simulation?
    fun getAll(): Flow<List<Simulation>>
    suspend fun remove(id: Long)
    suspend fun isEmpty(): Boolean
}