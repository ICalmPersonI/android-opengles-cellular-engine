package com.calmperson.cellularengine.domain.simulation

import it.unimi.dsi.fastutil.objects.ObjectCollection

public interface SimulationRepository {
    public fun put(simulation: Simulation)
    public fun get(id: Short): Simulation?
    public fun getAll(): ObjectCollection<Simulation>
    public fun remove(id: Short): Simulation?
    public fun contains(id: Short): Boolean
    public fun getNextId(): Short
}