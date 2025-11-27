package com.calmperson.core.simulation


public interface SimulationRepository {
    public fun put(simulation: Simulation)
    public fun get(id: Short): Simulation?
    public fun remove(id: Short): Simulation?
    public fun contains(id: Short): Boolean
    public fun getNextId(): Short
    public fun getAll(): Sequence<Map.Entry<Short, Simulation>>
}