package com.calmperson.simulation.api.statistics

import java.util.UUID

interface SimulationStatisticsBroadcast {
    fun subscribe(update: (Int, Int, Float) -> Unit): UUID
    fun unsubscribe(id: UUID)
    fun dispose()
}