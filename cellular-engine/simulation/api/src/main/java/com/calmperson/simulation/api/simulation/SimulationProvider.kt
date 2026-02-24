package com.calmperson.simulation.api.simulation

import com.calmperson.layout.api.SimulationBoundsProvider
import com.calmperson.spatial_grid.api.SpatialGridInstanceProvider

interface SimulationProvider {
    val spatialGridProvider: SpatialGridInstanceProvider
    val simulationBoundsProvider: SimulationBoundsProvider

    suspend fun get(id: Long): Simulation?
}