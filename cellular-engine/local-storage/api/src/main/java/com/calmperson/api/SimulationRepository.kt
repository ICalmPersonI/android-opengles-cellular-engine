package com.calmperson.api

import com.calmperson.api.simulation.Simulation

public interface SimulationRepository {
    public fun put(simulation: Simulation)
    public fun get(id: Short): Simulation?
    public fun remove(id: Short): Simulation?
    public fun contains(id: Short): Boolean
    public fun getNextId(): Short
    public fun getAll(): List<Simulation>
}