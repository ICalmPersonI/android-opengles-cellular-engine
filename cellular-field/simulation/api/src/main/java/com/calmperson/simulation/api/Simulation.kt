package com.calmperson.simulation.api

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.simulation.api.statistics.SimulationStatisticsBroadcast
import com.calmperson.spatial_grid.api.SpatialGridContent

interface Simulation {
    val id: Long
    val name: String
    val width: Int
    val height: Int
    val statisticsBroadcast: SimulationStatisticsBroadcast
    val rule: Rule

    val initFieldContent: SpatialGridContent
    val initPositions: Pair<Int, Int>

}