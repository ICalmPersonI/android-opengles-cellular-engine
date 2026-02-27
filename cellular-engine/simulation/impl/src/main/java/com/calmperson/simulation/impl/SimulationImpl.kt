package com.calmperson.simulation.impl

import com.calmperson.layout.api.SimulationBounds
import com.calmperson.simulation.api.simulation.rule.Rule
import com.calmperson.simulation.api.simulation.Simulation
import com.calmperson.simulation.impl.statistics.SimulationStatistics
import com.calmperson.simulation.api.simulation.statistics.SimulationStatisticsBroadcast
import com.calmperson.spatial_grid.api.SpatialGridInstance

internal class SimulationImpl(
    override val id: Long,
    override val bounds: SimulationBounds,
    override val spatialGridInstance: SpatialGridInstance,
    val statistics: SimulationStatistics,
    private var _rule: Rule,
) : Simulation {

    companion object {
        private val TAG = SimulationImpl::class.simpleName
    }

    override val statisticsBroadcast: SimulationStatisticsBroadcast
        get() = statistics.broadcast

    override val rule: Rule
        get() = _rule


    override suspend fun dispose() {
        spatialGridInstance.dispose()
        statisticsBroadcast.dispose()
        System.gc()
    }

}
