package com.calmperson.simulation.api.simulation.statistics

import java.util.UUID

interface SimulationStatisticsBroadcast {
    fun subscribe(update: (Int, Int, Float, List<Int>) -> Unit): UUID
    fun unsubscribe(id: UUID)
    fun dispose()
}