package com.calmperson.cellularengine.domain.simulation

public interface SimulationDataProvider {
    public fun get(id: Short): Simulation?
}