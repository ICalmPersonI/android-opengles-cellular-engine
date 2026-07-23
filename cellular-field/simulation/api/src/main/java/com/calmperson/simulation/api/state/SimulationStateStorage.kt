package com.calmperson.simulation.api.state

interface SimulationStateStorage {
    suspend fun putSpatialGridState(state: SpatialGridState)
    suspend fun putSpatialGridBoundsState(state: SpatialGridBoundsState)
    suspend fun putSimulationStatisticsState(state: SimulationStatisticsState)

    suspend fun getSpatialGridState(id: Long): SpatialGridState?
    suspend fun getSpatialGridBoundsState(id: Long): SpatialGridBoundsState?
    suspend fun getSimulationStatisticsState(id: Long): SimulationStatisticsState?

    suspend fun deleteSpatialGridState(id: Long)
    suspend fun deleteSpatialGridBoundsState(id: Long)
    suspend fun deleteSimulationStatisticsState(id: Long)
}