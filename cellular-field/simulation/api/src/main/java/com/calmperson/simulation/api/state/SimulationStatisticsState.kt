package com.calmperson.simulation.api.state

interface SimulationStatisticsState {
    val genNumber: Int
    val lastGenDuration: Int
    val averageGenDuration: Float
}