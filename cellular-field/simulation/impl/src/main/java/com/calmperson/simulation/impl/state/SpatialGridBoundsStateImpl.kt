package com.calmperson.simulation.impl.state

import com.calmperson.simulation.api.state.SpatialGridBoundsState
import kotlinx.serialization.Serializable

@Serializable
data class SpatialGridBoundsStateImpl(
    override val id: Long,
    override val minX: Int,
    override val minY: Int,
    override val maxX: Int,
    override val maxY: Int
) : SpatialGridBoundsState