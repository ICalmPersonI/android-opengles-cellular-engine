package com.calmperson.simulation.api.statistics


interface SimulationStatisticsManager {
    suspend fun create(id: Long)
    suspend fun get(id: Long): SimulationStatistics?
    suspend fun getAll(): List<SimulationStatistics>
    suspend fun remove(id: Long)

}