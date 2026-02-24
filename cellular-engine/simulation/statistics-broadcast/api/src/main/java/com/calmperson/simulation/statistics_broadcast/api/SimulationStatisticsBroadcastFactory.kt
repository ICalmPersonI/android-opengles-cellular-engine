package com.calmperson.simulation.statistics_broadcast.api

interface SimulationStatisticsBroadcastFactory {
    fun create(cellColorsNumber: Int): SimulationStatisticsBroadcast
}