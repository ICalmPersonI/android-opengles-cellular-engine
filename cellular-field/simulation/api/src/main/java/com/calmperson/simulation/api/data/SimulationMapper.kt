package com.calmperson.simulation.api.data

import com.calmperson.simulation.api.Simulation

interface SimulationMapper {
    fun toSimulation(entity: SimulationEntity): Simulation
    fun toEntity(simulation: Simulation): SimulationEntity
}