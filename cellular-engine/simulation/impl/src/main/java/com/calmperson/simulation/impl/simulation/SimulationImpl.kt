package com.calmperson.simulation.impl.simulation

import com.calmperson.layout.api.SimulationBounds
import com.calmperson.rule.api.Rule
import com.calmperson.simulation.api.simulation.Simulation
import com.calmperson.simulation.statistics_broadcast.api.SimulationStatisticsBroadcast
import com.calmperson.spatial_grid.api.SpatialGridInstance

internal class SimulationImpl(
    override val id: Long,
    override val bounds: SimulationBounds,
    override val spatialGridInstance: SpatialGridInstance,
    override val statisticsBroadcast: SimulationStatisticsBroadcast,
    private var _rule: Rule,
) : Simulation {

    companion object {
        private val TAG = SimulationImpl::class.simpleName
    }

    override val rule: Rule
        get() = _rule


    override suspend fun dispose() {
        System.gc()
    }

}
