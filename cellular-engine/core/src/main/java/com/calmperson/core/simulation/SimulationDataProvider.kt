package com.calmperson.core.simulation

public interface SimulationDataProvider {
    public fun get(id: Short): Simulation?
}