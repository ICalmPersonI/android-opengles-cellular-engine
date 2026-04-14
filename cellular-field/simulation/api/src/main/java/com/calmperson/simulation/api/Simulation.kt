package com.calmperson.simulation.api

import com.calmperson.rule.Rule
import com.calmperson.simulation.api.statistics.SimulationStatisticsBroadcast
import com.calmperson.spatial_grid.api.InitialContent

interface Simulation {
    val id: Long
    val name: String
    val width: Int
    val height: Int
    val statisticsBroadcast: SimulationStatisticsBroadcast
    val rule: Rule

    val initFieldContent: InitialContent
    val initPositions: Pair<Int, Int>

}