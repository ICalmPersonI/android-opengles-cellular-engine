package com.calmperson.simulation.statistics_broadcast.api

import java.util.UUID

interface SimulationStatisticsBroadcast {
    fun update(genDuration: Int, cellIdCountArray: IntArray? = null)
    fun subscribe(update: (Int, Int, Float, IntArray) -> Unit): UUID
}