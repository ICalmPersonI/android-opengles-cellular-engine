package com.calmperson.simulation.impl

import com.calmperson.api.gl.color.Color
import com.calmperson.layout.api.SpatialGridBounds
import com.calmperson.rule.api.Rule
import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.api.statistics.SimulationStatisticsBroadcast
import com.calmperson.simulation.impl.statistics.SimulationStatistics
import com.calmperson.spatial_grid.api.SpatialGridInstance

internal class SimulationImpl(
    override val id: Long,
    override val bounds: SpatialGridBounds,
    val spatialGridInstance: SpatialGridInstance,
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

    override fun setColorForCell(cellStateId: UByte, color: Color) {
        spatialGridInstance.cellStateColorTable.edit(cellStateId, color)
    }

    override fun fillWithRandomColors() {
        spatialGridInstance.cellStateColorTable.fillWithRandomColors()
    }

    override suspend fun dispose() {
        spatialGridInstance.dispose()
        statisticsBroadcast.dispose()
        System.gc()
    }

}
