package com.calmperson.simulation.api.statistics

import kotlinx.coroutines.flow.Flow


interface SimulationStatisticsManager {

    /**
     * Creates a new [SimulationStatistics] for the given ID.
     *
     * All collectors of [getAsFlow] for this ID receive the new instance.
     * Any previously created instance becomes unmanaged. It may continue to
     * exist if it is still referenced elsewhere, but it is no longer accessible
     * through this manager and will be garbage-collected once no references remain.
     */
    suspend fun create(id: Long)

    /**
     * Returns the current [SimulationStatistics] for the given ID,
     * or `null` if none exists.
     */
    suspend fun get(id: Long): SimulationStatistics?

    /**
     * Returns a [Flow] that emits the current [SimulationStatistics]
     * for the given ID and all subsequent replacements.
     */
    fun getAsFlow(id: Long): Flow<SimulationStatistics?>

    /**
     * Returns all currently managed [SimulationStatistics] instances.
     */
    suspend fun getAll(): List<SimulationStatistics>

    /**
     * Removes the [SimulationStatistics] associated with the given ID.
     */
    suspend fun remove(id: Long)

}