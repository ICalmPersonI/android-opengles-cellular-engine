package com.calmperson.simulation_runtime_controller.api.statistics

interface SimulationStatisticsData {
    val genNumber: Int
    val lastGenDuration: Int
    val averageGenDuration: Float
    val generationsPerSecond: Int
}