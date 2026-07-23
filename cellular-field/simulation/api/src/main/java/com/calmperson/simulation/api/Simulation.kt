package com.calmperson.simulation.api

import com.calmperson.spatial_grid.api.SpatialGridContent
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface Simulation {
    val id: Long
    val name: String
    val width: Int
    val height: Int

    val ruleId: Uuid

    val initFieldContent: SpatialGridContent
    val initPosition: Pair<Int, Int>

}