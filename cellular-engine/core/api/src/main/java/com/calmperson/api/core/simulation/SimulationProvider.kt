package com.calmperson.api.core.simulation

import java.util.UUID

public interface SimulationProvider {
    public fun get(id: UUID): Simulation?
}