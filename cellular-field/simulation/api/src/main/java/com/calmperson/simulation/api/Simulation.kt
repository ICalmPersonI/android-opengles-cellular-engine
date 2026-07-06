package com.calmperson.simulation.api

import com.calmperson.simulation.api.statistics.SimulationStatisticsBroadcast
import com.calmperson.spatial_grid.api.SpatialGridContent
import java.util.UUID

interface Simulation {
    val id: Long
    val name: String
    val width: Int
    val height: Int
    val statisticsBroadcast: SimulationStatisticsBroadcast
    val ruleId: UUID

    val initFieldContent: SpatialGridContent
    val initPositions: Pair<Int, Int>

}