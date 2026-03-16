package com.calmperson.simulation.api.statistics


interface SimulationStatisticsBroadcast {
    fun subscribe(update: (genNumber: Int, lastGenDuration: Int, averageGenDuration: Float, generationsPerSecond: Int) -> Unit)
    fun unsubscribe()
}