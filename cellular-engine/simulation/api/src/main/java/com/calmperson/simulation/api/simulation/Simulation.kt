package com.calmperson.simulation.api.simulation

import com.calmperson.layout.api.SimulationBounds
import com.calmperson.simulation.api.simulation.rule.Rule
import com.calmperson.simulation.api.simulation.statistics.SimulationStatisticsBroadcast
import com.calmperson.spatial_grid.api.SpatialGridInstance

interface Simulation {
    val id: Long
    val bounds: SimulationBounds
    val spatialGridInstance: SpatialGridInstance
    val statisticsBroadcast: SimulationStatisticsBroadcast
    val rule: Rule

    suspend fun dispose()
}