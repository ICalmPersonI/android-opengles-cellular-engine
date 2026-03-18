package com.calmperson.simulation.api.statistics

interface SimulationStatisticsData {
    val genNumber: Int
    val lastGenDuration: Int
    val averageGenDuration: Float
    val generationsPerSecond: Int
}