package com.calmperson.simulation.api.simulation

import com.calmperson.layout.api.SimulationBounds
import com.calmperson.rule.api.Rule
import com.calmperson.simulation.statistics_broadcast.api.SimulationStatisticsBroadcast
import com.calmperson.spatial_grid.api.SpatialGridInstance

interface Simulation {
    val id: Long
    val bounds: SimulationBounds
    val spatialGridInstance: SpatialGridInstance
    val statisticsBroadcast: SimulationStatisticsBroadcast
    val rule: Rule

    suspend fun dispose()
}