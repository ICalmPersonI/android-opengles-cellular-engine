package com.calmperson.simulation.impl

import com.calmperson.simulation.api.Simulation
import com.calmperson.spatial_grid.api.SpatialGridContent
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class SimulationImpl(
    override val id: Long,
    override val name: String,
    override val width: Int,
    override val height: Int,
    override val initFieldContent: SpatialGridContent,
    override val initPosition: Pair<Int, Int>,
    private var _ruleId: Uuid,
) : Simulation {

    companion object {
        private val TAG = SimulationImpl::class.simpleName
    }

    override val ruleId: Uuid
        get() = _ruleId

}
