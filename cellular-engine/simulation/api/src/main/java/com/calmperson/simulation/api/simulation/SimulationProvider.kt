package com.calmperson.simulation.api.simulation

import java.util.UUID

public interface SimulationProvider {
    public fun get(id: UUID): Simulation?
}