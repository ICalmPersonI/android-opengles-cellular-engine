package com.calmperson.api.simulation

public interface SimulationProvider {
    public fun get(id: Short): Simulation?
}