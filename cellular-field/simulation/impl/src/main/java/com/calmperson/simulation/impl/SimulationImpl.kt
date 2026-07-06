package com.calmperson.simulation.impl

import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.impl.statistics.SimulationStatistics
import com.calmperson.simulation.impl.statistics.SimulationStatisticsBroadcastImpl
import com.calmperson.spatial_grid.api.SpatialGridContent
import java.util.UUID

internal class SimulationImpl(
    override val id: Long,
    override val name: String,
    override val width: Int,
    override val height: Int,
    override val statisticsBroadcast: SimulationStatisticsBroadcastImpl,
    override val initFieldContent: SpatialGridContent,
    override val initPositions: Pair<Int, Int>,
    val statistics: SimulationStatistics,
    private var _ruleId: UUID,
) : Simulation {

    companion object {
        private val TAG = SimulationImpl::class.simpleName
    }

    override val ruleId: UUID
        get() = _ruleId

}
