package com.calmperson.simulation.api.simulation

interface SimulationProvider {
    suspend fun get(id: Long): Simulation?
}