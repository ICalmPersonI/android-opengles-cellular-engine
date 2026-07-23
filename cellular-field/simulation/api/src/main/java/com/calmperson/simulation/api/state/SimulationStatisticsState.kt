package com.calmperson.simulation.api.state

interface SimulationStatisticsState {
    val id: Long
    val genNumber: Int
    val lastGenDuration: Int
    val averageGenDuration: Float
}