package com.calmperson.simulation.api.simulation

interface SimulationProvider {
    fun get(id: Long): Simulation?
}