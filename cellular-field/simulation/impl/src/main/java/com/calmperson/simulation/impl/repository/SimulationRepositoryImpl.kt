package com.calmperson.simulation.impl.repository

import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.api.data.SimulationMapper
import com.calmperson.simulation.api.data.SimulationDao
import com.calmperson.simulation.api.data.SimulationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SimulationRepositoryImpl(
    private val dao: SimulationDao,
    private val mapper: SimulationMapper
) : SimulationRepository {

    private val simulations = dao.getAll()

    override suspend fun put(simulation: Simulation) {
        dao.insertAll(mapper.toEntity(simulation))
    }

    override suspend fun get(id: Long): Simulation? {
        return dao.findById(id)?.let(mapper::toSimulation)
    }

    override fun getAll(): Flow<List<Simulation>> = simulations.map { entities -> entities.map(mapper::toSimulation) }

    override suspend fun remove(id: Long) {
        dao.deleteById(id)
    }

    override suspend fun isEmpty(): Boolean = dao.getCount() == 0

}