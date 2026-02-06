package com.calmperson.simulation.api.statistic_broadcast

import java.util.UUID

interface SimulationStatisticBroadcast {
    public fun update(genDuration: Int, stateCountArray: IntArray? = null)
    public fun subscribe(update: (Int, Int, Float, IntArray) -> Unit): UUID
}