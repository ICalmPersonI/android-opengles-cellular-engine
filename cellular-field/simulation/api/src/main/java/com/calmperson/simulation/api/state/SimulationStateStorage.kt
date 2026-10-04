package com.calmperson.simulation.api.state

interface SimulationStateStorage {
    suspend fun putSpatialGridState(state: SpatialGridState)
    suspend fun putSimulationStatisticsState(state: SimulationStatisticsState)

    suspend fun getSpatialGridState(): SpatialGridState?
    suspend fun getSimulationStatisticsState(): SimulationStatisticsState?

    suspend fun deleteSpatialGridState()
    suspend fun deleteSimulationStatisticsState()
}